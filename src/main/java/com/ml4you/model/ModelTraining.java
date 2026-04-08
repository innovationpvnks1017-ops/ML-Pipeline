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

    private String datasetName;
    private String algorithm;
    private String learningType;

    private Double accuracy;
    private Double loss;
    private String userEmail;

    @Column(length = 5000)
    private String confusionMatrix;

    private LocalDateTime trainedAt;

    @Column(columnDefinition = "TEXT")
    private String confusionMatrixUrl;

    @Column(columnDefinition = "TEXT")
    private String featureImportanceUrl;

    @Column(columnDefinition = "TEXT")
    private String correlationUrl;

    @Column(columnDefinition = "TEXT")
    private String distributionUrl;

    private Double rmse;
    private Double r2;

    @Column(columnDefinition = "TEXT")
    private String regressionPlotUrl;

    @Column(columnDefinition = "TEXT")
    private String pcaUrl;

    @Column(columnDefinition = "LONGTEXT")
    private String customDataset;

    @Column(columnDefinition = "TEXT")
    private String kmeansUrl;

    @Column(columnDefinition = "TEXT")
    private String rlGraphUrl;

    private List<String> visualizations;
}