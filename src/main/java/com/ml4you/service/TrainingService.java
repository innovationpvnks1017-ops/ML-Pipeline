package com.ml4you.service;

import com.ml4you.model.ModelTraining;
import com.ml4you.respository.ModelTrainingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TrainingService {

    private final ModelTrainingRepository repo;

    private final String COLAB_URL = "https://danyell-prosodemic-nonpolemically.ngrok-free.dev/train";

    public ModelTraining train(ModelTraining request) {

        RestTemplate restTemplate = new RestTemplate();

        Map<String, Object> body = new HashMap<>();
        body.put("datasetName", request.getDatasetName());
        body.put("algorithm", request.getAlgorithm());
        body.put("customDataset", request.getCustomDataset());

        body.put("visualizations", List.of(
                "confusion_matrix",
                "feature_importance",
                "correlation",
                "distribution",
                "regression_plot"
        ));

        ResponseEntity<Map> response =
                restTemplate.postForEntity(COLAB_URL, body, Map.class);

        Map<String, Object> result = response.getBody();

        System.out.println("🔥 COLAB RESPONSE: " + result);

        if (result == null) {
            throw new RuntimeException("Colab returned null response");
        }

        // ================= SAFE METRICS =================
        request.setAccuracy(parseDouble(result.get("accuracy")));
        request.setLoss(parseDouble(result.get("loss")));
        request.setRmse(parseDouble(result.get("rmse")));
        request.setR2(parseDouble(result.get("r2")));

        // ================= VISUALS =================
        Object metricsObj = result.get("metrics");

        // ================= VISUALS (FIXED) =================
        request.setConfusionMatrixUrl(cleanUrl((String) result.get("confusionMatrixUrl")));
        request.setFeatureImportanceUrl(cleanUrl((String) result.get("featureImportanceUrl")));
        request.setCorrelationUrl(cleanUrl((String) result.get("correlationUrl")));
        request.setDistributionUrl(cleanUrl((String) result.get("distributionUrl")));

        request.setRegressionPlotUrl(cleanUrl((String) result.get("regressionPlotUrl")));
        request.setPcaUrl(cleanUrl((String) result.get("pcaUrl")));
        request.setKmeansUrl(cleanUrl((String) result.get("kmeansUrl")));
        request.setRlGraphUrl(cleanUrl((String) result.get("rlGraphUrl")));

        request.setTrainedAt(LocalDateTime.now());

        return repo.save(request);
    }

    // ================= SAFE PARSER =================
    private Double parseDouble(Object value) {
        if (value == null) return null;
        return Double.parseDouble(value.toString());
    }

    // ================= CLEAN URL =================
    private String cleanUrl(String url) {
        if (url == null) return null;
        return url.replace("\"", "").trim();
    }

    public List<ModelTraining> history() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "trainedAt"));
    }
}