package com.teamjjang.simulation;

import java.util.*;

public record Dependency(long predecessor, long successor, boolean overlapAllowed) {
    /**
     * a → b 연결을 풀어 두 작업을 동시에 진행한다.
     * b는 a의 선행 작업을, b의 후행 작업은 a의 완료를 여전히 기다려야 하므로 그 연결을 이어 준다.
     */
    public static List<Dependency> runInParallel(List<Dependency> dependencies, long a, long b) {
        Map<List<Long>, Dependency> result = new LinkedHashMap<>();
        for (Dependency edge : dependencies) {
            if (edge.predecessor != a || edge.successor != b) result.put(edge.key(), edge);
        }
        for (Dependency edge : dependencies) {
            Dependency bridge = null;
            if (edge.successor == a) bridge = new Dependency(edge.predecessor, b, edge.overlapAllowed);
            if (edge.predecessor == b) bridge = new Dependency(a, edge.successor, edge.overlapAllowed);
            if (bridge != null) result.putIfAbsent(bridge.key(), bridge);
        }
        return List.copyOf(result.values());
    }
    private List<Long> key() { return List.of(predecessor, successor); }
}
