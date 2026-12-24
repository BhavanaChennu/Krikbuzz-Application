package com.krikbuzz.krikbuzz.prediction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    Optional<Prediction> findByUserIdAndMatchIdAndInningsAndOverNo(
            Long userId, String matchId, int innings, int overNo);
    List<Prediction> findByMatchId(String matchId);
}
