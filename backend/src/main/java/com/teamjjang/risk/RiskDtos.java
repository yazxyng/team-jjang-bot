package com.teamjjang.risk;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class RiskDtos {
    private RiskDtos() {}
    /** change는 바로 전 기록과의 차이. 첫 기록이면 null이다. */
    public record HistoryItem(Long id, int probability, Integer change, RiskLevel level, String reason, Instant recordedAt) {}
    public enum SignalType { OVERLOAD, INACTIVITY, ISOLATION }
    /** level은 0 낮음, 1 보통, 2 높음. trend는 어제까지의 마지막 기록과 비교한 차이이며 비교할 기록이 없으면 null이다. */
    public record Signal(SignalType type, int level, Integer trend, int members) {}
    public enum OptionType { EXCLUDE, REASSIGN, PARALLEL }
    public record Option(String id, OptionType type, String title, String description, int probability, int gain, double daysSaved) {}
    public record Rescue(int probability, Integer previousProbability, RiskLevel level, List<Option> options) {}
    public record Apply(@NotBlank @Size(max = 100) String optionId) {}
    public record Applied(int before, int after, String reason) {}
}
