package com.teamjjang.simulation;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class ScheduleSimulatorTest {
    private static Job fixed(long id, long worker, double hours) { return new Job(id, worker, hours, hours, hours); }
    private static Dependency edge(long before, long after) { return new Dependency(before, after, false); }
    private static ScheduleSimulator.Result run(List<Job> jobs, List<Dependency> edges, long days) {
        return ScheduleSimulator.run(new ScheduleSimulator.Input(jobs, edges, Map.of(1L, 2, 2L, 2), days, 4000, 7));
    }

    @Test void chainAddsUpAcrossMembers() {
        var result = run(List.of(fixed(1, 1, 4), fixed(2, 2, 6)), List.of(edge(1, 2)), 5);
        assertThat(result.meanFinish()).isCloseTo(5, within(1e-9));
        assertThat(result.probability()).isEqualTo(1);
        assertThat(result.windows().get(2L).start()).isCloseTo(2, within(1e-9));
    }
    @Test void independentTasksRunInParallelOnlyForDifferentMembers() {
        assertThat(run(List.of(fixed(1, 1, 4), fixed(2, 2, 6)), List.of(), 5).meanFinish()).isCloseTo(3, within(1e-9));
        assertThat(run(List.of(fixed(1, 1, 4), fixed(2, 1, 6)), List.of(), 5).meanFinish()).isCloseTo(5, within(1e-9));
    }
    @Test void fillsWaitingTimeWithTasksThatCanStart() {
        // 2번 팀원은 1번 작업(2일)을 기다리는 동안 독립 작업 4(1일)를 먼저 끝낸다.
        var result = run(List.of(fixed(1, 1, 4), fixed(2, 2, 6), fixed(3, 2, 6), fixed(4, 2, 2)), List.of(edge(1, 2), edge(2, 3)), 20);
        assertThat(result.windows().get(4L)).isEqualTo(new ScheduleSimulator.Window(0, 1));
        assertThat(result.windows().get(2L).start()).isCloseTo(2, within(1e-9));
        assertThat(result.meanFinish()).isCloseTo(8, within(1e-9));
    }
    @Test void triangularSamplingMatchesTheKnownDistribution() {
        // 삼각분포(2, 4, 12): P(X ≤ 6) = 1 − 36/80 = 0.55, 평균 6. 하루 2시간이면 6시간은 3일.
        var result = run(List.of(new Job(1, 1, 2, 4, 12)), List.of(), 3);
        assertThat(result.probability()).isCloseTo(0.55, within(0.03));
        assertThat(result.meanFinish()).isCloseTo(3, within(0.05));
        assertThat(result.p80Finish()).isGreaterThan(result.p50Finish());
    }
    @Test void sameInputGivesSameResult() {
        var jobs = List.of(new Job(1, 1, 2, 4, 12), new Job(2, 2, 1, 5, 9));
        assertThat(run(jobs, List.of(edge(1, 2)), 4)).isEqualTo(run(jobs, List.of(edge(1, 2)), 4));
    }
    @Test void handlesFinishedEmptyAndImpossiblePlans() {
        assertThat(run(List.of(fixed(1, 1, 0)), List.of(), 0).probability()).isEqualTo(1);
        assertThat(run(List.of(), List.of(), 0).probability()).isEqualTo(1);
        assertThat(run(List.of(fixed(1, 1, 100)), List.of(), 5).probability()).isZero();
    }
    @Test void rejectsCyclesAndInvalidEstimates() {
        assertThatThrownBy(() -> run(List.of(fixed(1, 1, 1), fixed(2, 1, 1)), List.of(edge(1, 2), edge(2, 1)), 5))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Job(1, 1, 3, 2, 4)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Job(1, 1, 1, 2, Double.NaN)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void parallelizingKeepsTheSurroundingOrder() {
        var edges = Dependency.runInParallel(List.of(edge(1, 2), new Dependency(2, 3, true), edge(3, 4)), 2, 3);
        assertThat(edges).containsExactlyInAnyOrder(edge(1, 2), edge(1, 3), edge(3, 4), edge(2, 4));
    }
}
