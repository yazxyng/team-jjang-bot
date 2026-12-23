package com.teamjjang.simulation;

/** 한 작업의 남은 시간(3점 추정)과 담당자. 끝난 작업은 세 값이 모두 0이다. */
public record Job(long id, long workerId, double optimistic, double likely, double pessimistic) {
    public Job {
        if (!(optimistic >= 0 && optimistic <= likely && likely <= pessimistic && Double.isFinite(pessimistic))) {
            throw new IllegalArgumentException("Invalid remaining estimate");
        }
    }
    public boolean done() { return pessimistic == 0; }
    public double mean() { return (optimistic + likely + pessimistic) / 3; }
    /** 삼각분포의 역함수. u는 [0, 1)의 난수. */
    double sample(double u) {
        double range = pessimistic - optimistic;
        if (range == 0) return likely;
        double left = likely - optimistic;
        return u < left / range
                ? optimistic + Math.sqrt(u * range * left)
                : pessimistic - Math.sqrt((1 - u) * range * (pessimistic - likely));
    }
}
