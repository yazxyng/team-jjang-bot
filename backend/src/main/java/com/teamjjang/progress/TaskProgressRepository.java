package com.teamjjang.progress;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TaskProgressRepository extends JpaRepository<TaskProgress, Long> {
    List<TaskProgress> findByTask_IdOrderByIdDesc(Long taskId);
    /** 작업마다 가장 최근 기록 하나씩. */
    @Query("select p from TaskProgress p where p.id in (select max(q.id) from TaskProgress q where q.task.project.id = :projectId group by q.task.id)")
    List<TaskProgress> findLatestByProject(Long projectId);
    boolean existsByTask_Id(Long taskId);
}
