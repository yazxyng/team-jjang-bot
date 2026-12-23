package com.teamjjang.risk;

import com.teamjjang.project.Project;
import jakarta.persistence.*;
import java.time.Instant;

/** 계획이나 진행 상황이 바뀐 시점의 계산 결과. 같은 결과를 다시 계산할 수 있도록 계산 조건도 남긴다. */
@Entity
@Table(name = "risk_snapshots", indexes = @Index(name = "idx_risk_project_id", columnList = "project_id,id"))
public class RiskSnapshot {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    @Column(nullable = false)
    private int probability;
    @Column(nullable = false, length = 400)
    private String reason;
    @Column(nullable = false)
    private int overload;
    @Column(nullable = false)
    private int inactivity;
    @Column(nullable = false)
    private int isolation;
    @Column(nullable = false)
    private Instant recordedAt;
    @Column(nullable = false, length = 20)
    private String algorithmVersion;
    @Column(nullable = false)
    private int iterations;
    @Column(nullable = false)
    private long seed;
    protected RiskSnapshot() {}
    public RiskSnapshot(Project project, int probability, String reason, TeamSignals signals, Instant recordedAt,
                        String algorithmVersion, int iterations, long seed) {
        this.project = project; this.probability = probability; this.reason = reason;
        this.overload = signals.overload(); this.inactivity = signals.inactivity(); this.isolation = signals.isolation();
        this.recordedAt = recordedAt; this.algorithmVersion = algorithmVersion; this.iterations = iterations; this.seed = seed;
    }
    public Long getId() { return id; }
    public int getProbability() { return probability; }
    public String getReason() { return reason; }
    public Instant getRecordedAt() { return recordedAt; }
    public int[] signalLevels() { return new int[] {overload, inactivity, isolation}; }
}
