package com.teamjjang.task;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TaskDependencyRepository extends JpaRepository<TaskDependency, Long> {
    @Query("select d from TaskDependency d where d.successor.project.id = :projectId order by d.id")
    List<TaskDependency> findByProject(Long projectId);
    @Query("select d from TaskDependency d join fetch d.predecessor where d.successor.id = :taskId order by d.id")
    List<TaskDependency> findPredecessors(Long taskId);
    Optional<TaskDependency> findBySuccessor_IdAndPredecessor_Id(Long successorId, Long predecessorId);
    boolean existsBySuccessor_IdOrPredecessor_Id(Long successorId, Long predecessorId);
}
