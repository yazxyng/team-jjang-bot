package com.teamjjang.project;

import java.util.List;
import org.springframework.data.jpa.repository.*;

public interface ProjectUserRepository extends JpaRepository<ProjectUser, Long> {
    boolean existsByProject_IdAndUserId(Long projectId, Long userId);
    @Query("select u.project from ProjectUser u where u.userId = :userId order by u.project.id")
    List<Project> findProjects(Long userId);
}
