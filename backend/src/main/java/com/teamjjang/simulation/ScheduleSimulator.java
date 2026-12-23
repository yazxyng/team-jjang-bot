package com.teamjjang.simulation;

import java.util.*;

/**
 * Monte Carlo 일정 계산기. 시간의 단위는 "오늘 시작부터 지난 날 수"다.
 * 한 사람은 한 번에 한 작업만 한다. 시작할 수 있는 작업이 있으면 쉬지 않고, 여럿이면 뒤에 남은 일이 많은 작업부터 한다.
 */
public final class ScheduleSimulator {
    public static final String VERSION = "v1";
    private static final double NOT_SCHEDULED = -1;

    public record Input(List<Job> jobs, List<Dependency> dependencies, Map<Long, Integer> dailyHours,
                        long availableDays, int iterations, long seed) {}
    public record Window(double start, double end) {}
    public record Result(double probability, double meanFinish, double p50Finish, double p80Finish, Map<Long, Window> windows) {}

    private ScheduleSimulator() {}

    public static Result run(Input input) {
        if (input.iterations() < 1) throw new IllegalArgumentException("iterations must be positive");
        List<Job> jobs = order(input);
        int size = jobs.size(), iterations = input.iterations();
        Map<Long, Integer> index = new HashMap<>();
        for (int i = 0; i < size; i++) index.put(jobs.get(i).id(), i);

        int[][] predecessors = new int[size][];
        for (int i = 0; i < size; i++) {
            long id = jobs.get(i).id();
            predecessors[i] = input.dependencies().stream().filter(edge -> edge.successor() == id && index.containsKey(edge.predecessor()))
                    .mapToInt(edge -> index.get(edge.predecessor())).toArray();
        }
        Map<Long, Integer> workerIndex = new HashMap<>();
        int[] worker = new int[size];
        double[] hoursPerDay = new double[size];
        SplittableRandom[] random = new SplittableRandom[size];
        for (int i = 0; i < size; i++) {
            Job job = jobs.get(i);
            worker[i] = workerIndex.computeIfAbsent(job.workerId(), key -> workerIndex.size());
            hoursPerDay[i] = input.dailyHours().get(job.workerId());
            // 작업마다 난수열을 고정해, 계획을 바꿔 비교할 때 계획 차이만 결과에 나타나게 한다.
            random[i] = new SplittableRandom(input.seed() * 1_000_003L + job.id());
        }

        double[] finishes = new double[iterations], startSum = new double[size], endSum = new double[size];
        double[] end = new double[size], workerFree = new double[workerIndex.size()];
        int onTime = 0;
        for (int round = 0; round < iterations; round++) {
            Arrays.fill(workerFree, 0);
            double finish = 0;
            Arrays.fill(end, NOT_SCHEDULED);
            for (int count = 0; count < size; count++) {
                // 가장 일찍 시작할 수 있는 작업을 고른다. 같으면 앞선 순서(뒤에 남은 일이 많은 쪽)를 고른다.
                int i = -1;
                double start = Double.POSITIVE_INFINITY;
                for (int candidate = 0; candidate < size; candidate++) {
                    if (end[candidate] != NOT_SCHEDULED) continue;
                    double earliest = jobs.get(candidate).done() ? 0 : earliestStart(predecessors[candidate], end, workerFree[worker[candidate]]);
                    if (earliest < start) {
                        start = earliest;
                        i = candidate;
                    }
                }
                Job job = jobs.get(i);
                if (job.done()) {
                    end[i] = 0;
                    continue;
                }
                end[i] = start + job.sample(random[i].nextDouble()) / hoursPerDay[i];
                workerFree[worker[i]] = end[i];
                startSum[i] += start;
                endSum[i] += end[i];
                finish = Math.max(finish, end[i]);
            }
            finishes[round] = finish;
            if (finish <= input.availableDays()) onTime++;
        }
        Arrays.sort(finishes);
        Map<Long, Window> windows = new HashMap<>();
        for (int i = 0; i < size; i++) windows.put(jobs.get(i).id(), new Window(startSum[i] / iterations, endSum[i] / iterations));
        return new Result((double) onTime / iterations, Arrays.stream(finishes).average().orElse(0),
                quantile(finishes, 0.5), quantile(finishes, 0.8), windows);
    }

    /** 아직 배치하지 않은 선행 작업이 있으면 무한대. */
    private static double earliestStart(int[] predecessors, double[] end, double workerFree) {
        double start = workerFree;
        for (int predecessor : predecessors) {
            if (end[predecessor] == NOT_SCHEDULED) return Double.POSITIVE_INFINITY;
            start = Math.max(start, end[predecessor]);
        }
        return start;
    }

    private static double quantile(double[] sorted, double q) {
        return sorted[Math.max(0, (int) Math.ceil(q * sorted.length) - 1)];
    }

    /** 위상정렬. 시작할 수 있는 작업이 여럿이면 뒤따르는 작업까지의 평균 길이가 긴 것부터 고른다. */
    private static List<Job> order(Input input) {
        Map<Long, Job> jobs = new LinkedHashMap<>();
        input.jobs().forEach(job -> jobs.put(job.id(), job));
        Map<Long, List<Long>> successors = new HashMap<>();
        Map<Long, Integer> successorsLeft = new HashMap<>(), predecessorsLeft = new HashMap<>();
        Map<Long, List<Long>> predecessors = new HashMap<>();
        for (Dependency edge : input.dependencies()) {
            if (!jobs.containsKey(edge.predecessor()) || !jobs.containsKey(edge.successor())) continue;
            successors.computeIfAbsent(edge.predecessor(), key -> new ArrayList<>()).add(edge.successor());
            predecessors.computeIfAbsent(edge.successor(), key -> new ArrayList<>()).add(edge.predecessor());
            successorsLeft.merge(edge.predecessor(), 1, Integer::sum);
            predecessorsLeft.merge(edge.successor(), 1, Integer::sum);
        }
        // 끝에서부터 거꾸로 올라가며 "이 작업부터 끝까지 남은 길이"를 구한다.
        Map<Long, Double> tail = new HashMap<>();
        Deque<Long> queue = new ArrayDeque<>();
        jobs.keySet().stream().filter(id -> !successorsLeft.containsKey(id)).forEach(queue::add);
        while (!queue.isEmpty()) {
            long id = queue.pop();
            Job job = jobs.get(id);
            double longest = successors.getOrDefault(id, List.of()).stream().mapToDouble(tail::get).max().orElse(0);
            tail.put(id, longest + job.mean() / input.dailyHours().get(job.workerId()));
            for (long predecessor : predecessors.getOrDefault(id, List.of())) {
                if (successorsLeft.merge(predecessor, -1, Integer::sum) == 0) queue.add(predecessor);
            }
        }
        if (tail.size() != jobs.size()) throw new IllegalArgumentException("Dependencies contain a cycle");

        PriorityQueue<Long> ready = new PriorityQueue<>(Comparator.<Long>comparingDouble(id -> -tail.get(id)).thenComparing(id -> id));
        jobs.keySet().stream().filter(id -> !predecessorsLeft.containsKey(id)).forEach(ready::add);
        List<Job> ordered = new ArrayList<>();
        while (!ready.isEmpty()) {
            long id = ready.poll();
            ordered.add(jobs.get(id));
            for (long successor : successors.getOrDefault(id, List.of())) {
                if (predecessorsLeft.merge(successor, -1, Integer::sum) == 0) ready.add(successor);
            }
        }
        return ordered;
    }
}
