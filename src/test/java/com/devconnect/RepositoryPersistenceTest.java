package com.devconnect;

import com.devconnect.entity.Developer;
import com.devconnect.entity.Project;
import com.devconnect.repository.DeveloperRepository;
import com.devconnect.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RepositoryPersistenceTest {

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @BeforeEach
    void setUp() {
        projectRepository.deleteAll();
        developerRepository.deleteAll();
    }

    @Test
    @Transactional
    void repositoryQueries_findDistinctBySkillAndDeveloperId() {
        Developer dev1 = new Developer();
        dev1.setName("Ariyan");
        dev1.setEmail("ariyan@devconnect.io");
        dev1.setSkills(Set.of("Java", "Spring Boot"));
        dev1 = developerRepository.save(dev1);

        Developer dev2 = new Developer();
        dev2.setName("Maya");
        dev2.setEmail("maya@devconnect.io");
        dev2.setSkills(Set.of("React", "TypeScript"));
        dev2 = developerRepository.save(dev2);

        Project project = new Project();
        project.setTitle("DevConnect API");
        project.setRequiredSkills(Set.of("Java", "MySQL"));
        project.setDevelopers(Set.of(dev1, dev2));
        project = projectRepository.save(project);

        assertThat(developerRepository.existsByEmailIgnoreCase("ARIYAN@DEVCONNECT.IO")).isTrue();
        assertThat(developerRepository.existsByEmailIgnoreCaseAndIdNot("ariyan@devconnect.io", dev1.getId())).isFalse();
        assertThat(developerRepository.existsByEmailIgnoreCaseAndIdNot("ariyan@devconnect.io", dev2.getId())).isTrue();

        List<Developer> javaDevs = developerRepository.findDistinctBySkillIgnoreCase("java");
        assertThat(javaDevs).extracting(Developer::getId).containsExactly(dev1.getId());

        assertThat(projectRepository.existsByTitleIgnoreCase("devconnect api")).isTrue();
        assertThat(projectRepository.existsByTitleIgnoreCaseAndIdNot("devconnect api", project.getId())).isFalse();

        List<Project> mysqlProjects = projectRepository.findDistinctBySkillIgnoreCase("mysql");
        assertThat(mysqlProjects).extracting(Project::getId).containsExactly(project.getId());

        List<Project> dev1Projects = projectRepository.findDistinctByDeveloperId(dev1.getId());
        assertThat(dev1Projects).extracting(Project::getId).containsExactly(project.getId());
    }
}
