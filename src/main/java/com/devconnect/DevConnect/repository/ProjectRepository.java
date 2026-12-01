package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Project> findOneByProjectId(Long projectId);

    @Query("""
            select distinct p from Project p
            left join p.skills skillName
            left join p.techStack tech
            where lower(skillName) = lower(:skill) or lower(tech.name) = lower(:skill)
            order by p.projectId
            """)
    List<Project> findBySkill(@Param("skill") String skill);

    @Query("""
            select distinct p from Project p left join p.members m left join m.developer memberDeveloper
            where p.projectOwner.id = :developerId or memberDeveloper.id = :developerId
            order by p.projectId
            """)
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
