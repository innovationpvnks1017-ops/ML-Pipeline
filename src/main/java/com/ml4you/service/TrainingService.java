package com.ml4you.service;

import com.ml4you.model.ModelTraining;
import com.ml4you.respository.ModelTrainingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TrainingService {

    private final ModelTrainingRepository repo;
    private final RestTemplate restTemplate = new RestTemplate();

    private final String COLAB_URL = "http://127.0.0.1:5000";

    public List<Map<String, String>> analyzeCsv(String base64) {
        Map<String, String> body = Map.of("customDataset", base64);
        try {
            Map<String, Object> response = restTemplate.postForObject(COLAB_URL + "/analyze-csv", body, Map.class);
            return (List<Map<String, String>>) response.get("columns");
        } catch (Exception e) {
            throw new RuntimeException("Analysis Failed. Verify Python server.");
        }
    }

    // 🔥 REWRITTEN: Now accepts userEmail to establish ownership
    public ModelTraining train(Map<String, Object> payload, String userEmail) {
        payload.putIfAbsent("visualizations", List.of(
                "confusion_matrix", "feature_importance", "correlation", "distribution", "regression_plot", "kmeans", "pca"
        ));

        ResponseEntity<Map> response = restTemplate.postForEntity(COLAB_URL + "/train", payload, Map.class);
        Map<String, Object> result = response.getBody();

        if (result == null) throw new RuntimeException("Python server returned empty response.");

        ModelTraining mt = new ModelTraining();
        mt.setUserEmail(userEmail); // 🔥 Critical: Set the owner
        mt.setDatasetName((String) payload.get("datasetName"));
        mt.setAlgorithm((String) payload.get("algorithm"));

        // Safely parse metrics
        mt.setAccuracy(parseDouble(result.get("accuracy")));
        mt.setLoss(parseDouble(result.get("loss")));
        mt.setRmse(parseDouble(result.get("rmse")));
        mt.setR2(parseDouble(result.get("r2")));

        // Map Visual URLs
        mt.setConfusionMatrixUrl((String) result.get("confusionMatrixUrl"));
        mt.setFeatureImportanceUrl((String) result.get("featureImportanceUrl"));
        mt.setCorrelationUrl((String) result.get("correlationUrl"));
        mt.setDistributionUrl((String) result.get("distributionUrl"));
        mt.setRegressionPlotUrl((String) result.get("regressionPlotUrl"));
        mt.setKmeansUrl((String) result.get("kmeansUrl"));
        mt.setPcaUrl((String) result.get("pcaUrl"));

        mt.setTrainedAt(LocalDateTime.now());
        return repo.save(mt);
    }

    private Double parseDouble(Object val) {
        if (val == null || val.toString().equalsIgnoreCase("NaN") || val.toString().equalsIgnoreCase("null")) {
            return null;
        }
        return Double.parseDouble(val.toString());
    }

    // 🔥 REWRITTEN: User-specific history
    public List<ModelTraining> getUserHistory(String email) {
        return repo.findByUserEmail(email, Sort.by(Sort.Direction.DESC, "trainedAt"));
    }

    // 🔥 NEW: Admin global history
    public List<ModelTraining> getAllHistory() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "trainedAt"));
    }
}