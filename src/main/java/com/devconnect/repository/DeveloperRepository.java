package com.devconnect.repository;

import com.devconnect.entity.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Developer} entities.
 */
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s) = LOWER(:skill)")
    List<Developer> findDistinctBySkillIgnoreCase(@Param("skill") String skill);
}
