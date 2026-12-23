package com.teamjjang.risk;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskSnapshotRepository extends JpaRepository<RiskSnapshot, Long> {
    List<RiskSnapshot> findTop100ByProject_IdOrderByIdDesc(Long projectId);
    Optional<RiskSnapshot> findFirstByProject_IdOrderByIdDesc(Long projectId);
    Optional<RiskSnapshot> findFirstByProject_IdOrderByIdAsc(Long projectId);
    Optional<RiskSnapshot> findFirstByProject_IdAndProbabilityNotOrderByIdDesc(Long projectId, int probability);
    Optional<RiskSnapshot> findFirstByProject_IdAndRecordedAtBeforeOrderByIdDesc(Long projectId, Instant time);
}
