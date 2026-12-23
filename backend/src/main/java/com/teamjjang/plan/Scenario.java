package com.teamjjang.plan;

import java.util.Map;
import java.util.Set;

/** 저장된 계획에 가정으로 덧씌우는 변경. parallel은 연결을 풀 [선행, 후행] 작업 번호다. */
public record Scenario(Set<Long> excluded, Map<Long, Long> reassigned, Set<Long> finished, long[] parallel) {
    public static final Scenario CURRENT = new Scenario(Set.of(), Map.of(), Set.of(), null);
    public static Scenario exclude(long taskId) { return new Scenario(Set.of(taskId), Map.of(), Set.of(), null); }
    public static Scenario reassign(long taskId, long memberId) { return new Scenario(Set.of(), Map.of(taskId, memberId), Set.of(), null); }
    public static Scenario finish(long taskId) { return new Scenario(Set.of(), Map.of(), Set.of(taskId), null); }
    public static Scenario parallel(long predecessor, long successor) {
        return new Scenario(Set.of(), Map.of(), Set.of(), new long[] {predecessor, successor});
    }
    /** 같은 사람이 두 작업을 맡고 있으면 뒤 작업을 다른 팀원에게 넘겨야 동시에 진행할 수 있다. */
    public static Scenario parallel(long predecessor, long successor, long memberId) {
        return new Scenario(Set.of(), Map.of(successor, memberId), Set.of(), new long[] {predecessor, successor});
    }
}
