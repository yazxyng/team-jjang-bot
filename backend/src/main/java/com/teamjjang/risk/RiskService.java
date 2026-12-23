package com.teamjjang.risk;

import com.teamjjang.plan.PlanReader;
import com.teamjjang.plan.PlanState;
import com.teamjjang.plan.Scenario;
import com.teamjjang.simulation.ScheduleSimulator;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RiskService {
    private final RiskSnapshotRepository snapshots;
    private final PlanReader reader;
    private final Clock clock;
    public RiskService(RiskSnapshotRepository snapshots, PlanReader reader, Clock clock) {
        this.snapshots = snapshots; this.reader = reader; this.clock = clock;
    }

    /** 확률이나 팀 신호가 바뀌었을 때만 이력을 남긴다. 호출하는 쪽에서 프로젝트를 잠근 상태여야 한다. */
    @Transactional
    public void record(Long projectId, String reason) {
        PlanState state = reader.read(projectId);
        if (state.activeTasks().isEmpty()) return;
        int probability = PlanState.percentOf(state.simulate(Scenario.CURRENT));
        Instant now = clock.instant();
        TeamSignals signals = TeamSignals.evaluate(state, planStart(projectId, now), now);
        var last = snapshots.findFirstByProject_IdOrderByIdDesc(projectId);
        if (last.isPresent() && last.get().getProbability() == probability
                && Arrays.equals(last.get().signalLevels(), signals.levels())) return;
        snapshots.save(new RiskSnapshot(state.project(), probability, reason, signals, now,
                ScheduleSimulator.VERSION, PlanState.ITERATIONS, PlanState.SEED));
    }

    /** 지금과 다른 값을 가졌던 가장 최근 확률. */
    public Integer previousProbability(Long projectId, int current) {
        return snapshots.findFirstByProject_IdAndProbabilityNotOrderByIdDesc(projectId, current)
                .map(RiskSnapshot::getProbability).orElse(null);
    }

    public List<RiskDtos.HistoryItem> history(Long projectId) {
        reader.read(projectId);
        List<RiskSnapshot> rows = snapshots.findTop100ByProject_IdOrderByIdDesc(projectId);
        List<RiskDtos.HistoryItem> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            RiskSnapshot row = rows.get(i);
            Integer change = i + 1 < rows.size() ? row.getProbability() - rows.get(i + 1).getProbability() : null;
            result.add(new RiskDtos.HistoryItem(row.getId(), row.getProbability(), change, RiskLevel.of(row.getProbability()),
                    row.getReason(), row.getRecordedAt()));
        }
        return result;
    }

    public List<RiskDtos.Signal> signals(Long projectId) {
        PlanState state = reader.read(projectId);
        Instant now = clock.instant();
        TeamSignals current = TeamSignals.evaluate(state, planStart(projectId, now), now);
        Instant startOfToday = state.today().atStartOfDay(clock.getZone()).toInstant();
        int[] before = snapshots.findFirstByProject_IdAndRecordedAtBeforeOrderByIdDesc(projectId, startOfToday)
                .map(RiskSnapshot::signalLevels).orElse(null);
        int[] members = {current.overloadedMembers(), current.inactiveMembers(), current.isolatedMembers()};
        List<RiskDtos.Signal> result = new ArrayList<>();
        for (var type : RiskDtos.SignalType.values()) {
            int i = type.ordinal(), level = current.levels()[i];
            result.add(new RiskDtos.Signal(type, level, before == null ? null : level - before[i], members[i]));
        }
        return result;
    }

    private Instant planStart(Long projectId, Instant fallback) {
        return snapshots.findFirstByProject_IdOrderByIdAsc(projectId).map(RiskSnapshot::getRecordedAt).orElse(fallback);
    }
}
