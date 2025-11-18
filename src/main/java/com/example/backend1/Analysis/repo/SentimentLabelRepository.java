package com.example.backend1.Analysis.repo;

import com.example.backend1.Analysis.model.SentimentLabel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SentimentLabelRepository extends JpaRepository<SentimentLabel, Long> {
}
