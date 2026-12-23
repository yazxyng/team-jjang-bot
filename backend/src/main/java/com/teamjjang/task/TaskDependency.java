package com.teamjjang.task;

import jakarta.persistence.*;

/** predecessor가 끝나야 successor를 시작할 수 있다. */
@Entity
@Table(name = "task_dependencies", uniqueConstraints =
        @UniqueConstraint(name = "uk_task_dependency", columnNames = {"successor_id", "predecessor_id"}))
public class TaskDependency {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "successor_id", nullable = false)
    private Task successor;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "predecessor_id", nullable = false)
    private Task predecessor;
    /** 팀이 "필요하면 동시에 진행해도 된다"고 표시한 연결. RESCUE의 병렬 진행 대안에만 쓴다. */
    @Column(nullable = false)
    private boolean overlapAllowed;
    protected TaskDependency() {}
    public TaskDependency(Task successor, Task predecessor, boolean overlapAllowed) {
        this.successor = successor; this.predecessor = predecessor; this.overlapAllowed = overlapAllowed;
    }
    public Long getId() { return id; }
    public Task getSuccessor() { return successor; }
    public Task getPredecessor() { return predecessor; }
    public Long getSuccessorId() { return successor.getId(); }
    public Long getPredecessorId() { return predecessor.getId(); }
    public boolean isOverlapAllowed() { return overlapAllowed; }
}
