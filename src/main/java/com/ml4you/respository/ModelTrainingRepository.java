package com.ml4you.respository;

import com.ml4you.model.ModelTraining;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModelTrainingRepository extends JpaRepository<ModelTraining, Long> {
    List<ModelTraining> findByUserEmail(String email, Sort sort);
}