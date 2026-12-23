package com.teamjjang.risk;

public enum RiskLevel {
    SAFE, CAUTION, DANGER;
    public static RiskLevel of(int probability) {
        return probability >= 70 ? SAFE : probability >= 50 ? CAUTION : DANGER;
    }
}
