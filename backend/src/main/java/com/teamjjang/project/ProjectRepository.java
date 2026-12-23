package com.teamjjang.project;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Project p where p.id = :id")
    Optional<Project> findLockedById(Long id);
    Optional<Project> findByInviteCode(String inviteCode);
    @Query("select p.id from Project p where p.deadline >= :date order by p.id")
    List<Long> findIdsOpenOn(LocalDate date);
}
