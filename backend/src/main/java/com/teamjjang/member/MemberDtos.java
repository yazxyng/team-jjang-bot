package com.teamjjang.member;

import jakarta.validation.constraints.*;

public final class MemberDtos {
    private MemberDtos() {}
    public record Create(@NotBlank @Size(max = 50) String name,
                         @NotBlank @Size(max = 50) String role,
                         @Min(1) @Max(5) Integer confidence,
                         @Min(1) @Max(12) Integer dailyHours) {}
    public record Update(@NotBlank @Size(max=50) String name, @NotBlank @Size(max=50) String role,
                         @Min(1) @Max(5) Integer confidence,
                         @Min(1) @Max(12) Integer dailyHours) {}
    public record View(Long id, Long projectId, String name, String role, int confidence, int dailyHours) {
        public static View from(Member member) {
            return new View(member.getId(), member.getProjectId(), member.getName(), member.getRole(),
                    member.getConfidence(), member.getDailyHours());
        }
    }
}
