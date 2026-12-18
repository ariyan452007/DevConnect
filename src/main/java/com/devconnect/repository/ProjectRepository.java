package com.devconnect.repository;

import com.devconnect.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Project} entities.
 */
public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.requiredSkills s WHERE LOWER(s) = LOWER(:skill)")
    List<Project> findDistinctBySkillIgnoreCase(@Param("skill") String skill);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.developers d WHERE d.id = :developerId")
    List<Project> findDistinctByDeveloperId(@Param("developerId") Long developerId);
}
