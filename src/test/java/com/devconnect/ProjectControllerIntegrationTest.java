package com.devconnect;

import com.devconnect.entity.Project;
import com.devconnect.repository.DeveloperRepository;
import com.devconnect.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProjectControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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
    void createProject_ignoresClientIdAndTimestamp_resolvesDevelopers_andNoRecursion() throws Exception {
        long dev1 = createDeveloper("Alice", "alice@example.com");
        long dev2 = createDeveloper("Bob", "bob@example.com");

        String payload = """
                {
                  "id": 7777,
                  "createdAt": "1999-12-31T23:59:59",
                  "title": "DevConnect Platform",
                  "description": "Developer collaboration backend",
                  "repoUrl": "https://github.com/ariyan452007/DevConnect",
                  "requiredSkills": ["Java", "Spring Boot"],
                  "developerIds": [%d, %d]
                }
                """.formatted(dev1, dev2);

        MvcResult result = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("DevConnect Platform")))
                .andExpect(jsonPath("$.status", is("PLANNING")))
                .andExpect(jsonPath("$.requiredSkills", containsInAnyOrder("Java", "Spring Boot")))
                .andExpect(jsonPath("$.developerIds", containsInAnyOrder((int) dev1, (int) dev2)))
                .andExpect(jsonPath("$.developers").doesNotExist())
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.propertyNames()).containsExactlyInAnyOrder(
                "id", "title", "description", "status", "repoUrl", "requiredSkills", "developerIds", "createdAt"
        );
        long projectId = json.get("id").asLong();
        assertThat(projectId).isNotEqualTo(7777L);
        assertThat(LocalDateTime.parse(json.get("createdAt").asString()).getYear()).isGreaterThanOrEqualTo(2025);

        mockMvc.perform(get("/api/developers/{id}", dev1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectIds", containsInAnyOrder((int) projectId)));
    }

    @Test
    void getProjectById_andListAllProjects() throws Exception {
        long dev1 = createDeveloper("Alice", "alice@example.com");
        long proj1 = createProject("API Gateway", "[\"Java\"]", "[" + dev1 + "]");
        createProject("Analytics Engine", "[\"Python\"]", "[]");

        mockMvc.perform(get("/api/projects/{id}", proj1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) proj1)))
                .andExpect(jsonPath("$.title", is("API Gateway")));

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void putProject_replacesAllPermittedFields_andPreservesIdAndCreatedAt() throws Exception {
        long dev1 = createDeveloper("Alice", "alice@example.com");
        long dev2 = createDeveloper("Bob", "bob@example.com");
        long projectId = createProject("Old Title", "[\"Java\"]", "[" + dev1 + "]");
        LocalDateTime originalCreatedAt = projectRepository.findById(projectId).orElseThrow().getCreatedAt();

        String putPayload = """
                {
                  "title": "New Title",
                  "description": null,
                  "status": "IN_PROGRESS",
                  "repoUrl": "https://github.com/org/new-repo",
                  "requiredSkills": ["Docker", "Kubernetes"],
                  "developerIds": [%d]
                }
                """.formatted(dev2);

        mockMvc.perform(put("/api/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) projectId)))
                .andExpect(jsonPath("$.title", is("New Title")))
                .andExpect(jsonPath("$.description", nullValue()))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.requiredSkills", containsInAnyOrder("Docker", "Kubernetes")))
                .andExpect(jsonPath("$.developerIds", containsInAnyOrder((int) dev2)));

        Project updated = projectRepository.findById(projectId).orElseThrow();
        assertThat(updated.getCreatedAt()).isEqualTo(originalCreatedAt);
    }

    @Test
    void patchProject_updatesSuppliedFields_andPreservesUntouchedAndExplicitNullFields() throws Exception {
        long dev1 = createDeveloper("Alice", "alice@example.com");
        long projectId = createProject("DevConnect", "[\"Java\", \"Spring Boot\"]", "[" + dev1 + "]");

        String patchPayload = """
                {
                  "title": null,
                  "status": "COMPLETED"
                }
                """;

        mockMvc.perform(patch("/api/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("DevConnect")))
                .andExpect(jsonPath("$.description", is("Initial description")))
                .andExpect(jsonPath("$.status", is("COMPLETED")))
                .andExpect(jsonPath("$.requiredSkills", containsInAnyOrder("Java", "Spring Boot")))
                .andExpect(jsonPath("$.developerIds", containsInAnyOrder((int) dev1)));
    }

    @Test
    void searchProjectsBySkill_andGetProjectsByDeveloperId() throws Exception {
        long dev1 = createDeveloper("Alice", "alice@example.com");
        long dev2 = createDeveloper("Bob", "bob@example.com");

        long p1 = createProject("Spring Microservice", "[\"Java\", \"Spring Boot\"]", "[" + dev1 + ", " + dev2 + "]");
        createProject("Data Pipeline", "[\"Python\", \"Spark\"]", "[" + dev2 + "]");

        mockMvc.perform(get("/api/projects/search").param("skill", "spring boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is((int) p1)));

        mockMvc.perform(get("/api/projects/search").param("skill", "COBOL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/projects/developer/{developerId}", dev1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Spring Microservice")));

        mockMvc.perform(get("/api/projects/developer/{developerId}", dev2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void projectErrors_unknownProject_unknownDeveloper_duplicateTitle_duplicateRelationship() throws Exception {
        long dev1 = createDeveloper("Alice", "alice@example.com");
        createProject("Unique Project", "[\"Java\"]", "[" + dev1 + "]");

        mockMvc.perform(get("/api/projects/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/projects/developer/99999"))
                .andExpect(status().isNotFound());

        String unknownDevPayload = """
                {
                  "title": "Valid Title",
                  "developerIds": [99999]
                }
                """;
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(unknownDevPayload))
                .andExpect(status().isNotFound());

        String duplicateTitlePayload = """
                {
                  "title": "unique project"
                }
                """;
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateTitlePayload))
                .andExpect(status().isConflict());

        String duplicateDevRelationshipPayload = """
                {
                  "title": "Another Project",
                  "developerIds": [%d, %d]
                }
                """.formatted(dev1, dev1);
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateDevRelationshipPayload))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"  \"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/projects/search").param("skill", "  "))
                .andExpect(status().isBadRequest());
    }

    private long createDeveloper(String name, String email) throws Exception {
        String payload = """
                {
                  "name": "%s",
                  "email": "%s",
                  "skills": ["Java"]
                }
                """.formatted(name, email);

        MvcResult result = mockMvc.perform(post("/api/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createProject(String title, String skillsJsonArray, String devIdsJsonArray) throws Exception {
        String payload = """
                {
                  "title": "%s",
                  "description": "Initial description",
                  "status": "PLANNING",
                  "repoUrl": "https://github.com/org/repo",
                  "requiredSkills": %s,
                  "developerIds": %s
                }
                """.formatted(title, skillsJsonArray, devIdsJsonArray);

        MvcResult result = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
