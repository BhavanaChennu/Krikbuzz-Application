package com.krikbuzz.krikbuzz.match;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

public interface BallRepository extends JpaRepository<Ball, Long> {
    Optional<Ball> findTopByMatchIdOrderBySeqDesc(String matchId);
    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeq(String matchId, long seq);
    List<Ball> findByMatchIdAndInningsOrderBySeq(String matchId, int innings);
    @Transactional
    void deleteByMatchIdAndSeqLessThan(String matchId, long seq);
}