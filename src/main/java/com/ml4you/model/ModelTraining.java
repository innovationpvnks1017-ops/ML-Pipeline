package com.ml4you.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
public class ModelTraining {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userEmail;
    private String datasetName;
    private String algorithm;
    private String learningType;

    // Metrics
    private Double accuracy;
    private Double loss;
    private Double rmse;
    private Double r2;

    // --- 📅 DATE & TIMESTAMP LOGIC ---
    @Column(nullable = false, updatable = false)
    private LocalDateTime trainedAt;

    /**
     * Automatically sets the timestamp before the record is inserted into MySQL.
     */
    @PrePersist
    protected void onCreate() {
        this.trainedAt = LocalDateTime.now();
    }

    // --- 📊 VISUALIZATION URLS ---
    @Column(columnDefinition = "TEXT")
    private String confusionMatrixUrl;

    @Column(columnDefinition = "TEXT")
    private String featureImportanceUrl;

    @Column(columnDefinition = "TEXT")
    private String correlationUrl;

    @Column(columnDefinition = "TEXT")
    private String distributionUrl;

    @Column(columnDefinition = "TEXT")
    private String regressionPlotUrl;

    @Column(columnDefinition = "TEXT")
    private String pcaUrl;

    @Column(columnDefinition = "TEXT")
    private String kmeansUrl;

    @Column(columnDefinition = "TEXT")
    private String rlGraphUrl;

    // --- 🧬 DATA & CONFIG ---
    @Column(columnDefinition = "LONGTEXT")
    private String customDataset;

    @ElementCollection // Necessary for storing a List of Strings in JPA
    @CollectionTable(name = "training_visualizations", joinColumns = @JoinColumn(name = "training_id"))
    @Column(name = "visualization_name")
    private List<String> visualizations;
}