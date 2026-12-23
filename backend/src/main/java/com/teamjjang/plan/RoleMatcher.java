package com.teamjjang.plan;

import java.util.Map;
import java.util.Set;

/** 자유롭게 입력한 역할과 작업 분야를 비교한다. */
public final class RoleMatcher {
    private static final Map<String, Set<String>> ALIASES = Map.of(
            "개발", Set.of("백엔드", "프론트엔드", "프론트", "코딩", "프로그래밍"),
            "디자인", Set.of("ui", "ux"),
            "조사", Set.of("리서치", "자료"));
    private RoleMatcher() {}
    public static boolean matches(String role, String category) {
        if (role == null || category == null) return false;
        String normalized = role.toLowerCase();
        return normalized.contains(category.toLowerCase())
                || ALIASES.getOrDefault(category, Set.of()).stream().anyMatch(normalized::contains);
    }
}
