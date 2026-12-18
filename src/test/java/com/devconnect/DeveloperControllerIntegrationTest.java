package com.devconnect;

import com.devconnect.entity.Developer;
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
class DeveloperControllerIntegrationTest {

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
    void createDeveloper_ignoresClientIdAndTimestamp_andPersists() throws Exception {
        String payload = """
                {
                  "id": 9999,
                  "createdAt": "2000-01-01T00:00:00",
                  "name": "Ariyan Sonawane",
                  "email": "ariyan@example.com",
                  "bio": "Backend Java developer",
                  "githubUrl": "https://github.com/ariyan452007",
                  "skills": ["Java", "Spring Boot", "MySQL"]
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Ariyan Sonawane")))
                .andExpect(jsonPath("$.email", is("ariyan@example.com")))
                .andExpect(jsonPath("$.bio", is("Backend Java developer")))
                .andExpect(jsonPath("$.githubUrl", is("https://github.com/ariyan452007")))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "Spring Boot", "MySQL")))
                .andExpect(jsonPath("$.projectIds", hasSize(0)))
                .andExpect(jsonPath("$.projects").doesNotExist())
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.propertyNames()).containsExactlyInAnyOrder(
                "id", "name", "email", "bio", "githubUrl", "skills", "projectIds", "createdAt"
        );
        long createdId = json.get("id").asLong();
        assertThat(createdId).isNotEqualTo(9999L);

        LocalDateTime createdAt = LocalDateTime.parse(json.get("createdAt").asString());
        assertThat(createdAt.getYear()).isGreaterThanOrEqualTo(2025);

        Developer persisted = developerRepository.findById(createdId).orElseThrow();
        assertThat(persisted.getEmail()).isEqualTo("ariyan@example.com");
    }

    @Test
    void getDeveloperById_andListAllDevelopers() throws Exception {
        long dev1 = createDeveloperViaApi("Alice", "alice@example.com", "[\"Java\"]");
        createDeveloperViaApi("Bob", "bob@example.com", "[\"Python\"]");

        mockMvc.perform(get("/api/developers/{id}", dev1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) dev1)))
                .andExpect(jsonPath("$.name", is("Alice")));

        mockMvc.perform(get("/api/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void putDeveloper_replacesFields_andPreservesIdAndCreatedAt() throws Exception {
        long id = createDeveloperViaApi("Alice", "alice@example.com", "[\"Java\", \"SQL\"]");
        LocalDateTime originalCreatedAt = developerRepository.findById(id).orElseThrow().getCreatedAt();

        String putPayload = """
                {
                  "name": "Alice Updated",
                  "email": "alice.updated@example.com",
                  "bio": null,
                  "githubUrl": "https://github.com/alice-new",
                  "skills": ["Kotlin"]
                }
                """;

        mockMvc.perform(put("/api/developers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) id)))
                .andExpect(jsonPath("$.name", is("Alice Updated")))
                .andExpect(jsonPath("$.email", is("alice.updated@example.com")))
                .andExpect(jsonPath("$.bio", nullValue()))
                .andExpect(jsonPath("$.githubUrl", is("https://github.com/alice-new")))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Kotlin")));

        Developer updated = developerRepository.findById(id).orElseThrow();
        assertThat(updated.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(updated.getBio()).isNull();
    }

    @Test
    void patchDeveloper_updatesSuppliedFields_andPreservesUntouchedAndExplicitNullFields() throws Exception {
        long id = createDeveloperViaApi("Alice", "alice@example.com", "[\"Java\", \"Spring Boot\"]");

        String patchPayload = """
                {
                  "name": "Alice Patched",
                  "email": null,
                  "bio": "Updated bio only"
                }
                """;

        mockMvc.perform(patch("/api/developers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Alice Patched")))
                .andExpect(jsonPath("$.email", is("alice@example.com")))
                .andExpect(jsonPath("$.bio", is("Updated bio only")))
                .andExpect(jsonPath("$.githubUrl", is("https://github.com/default")))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "Spring Boot")));

        Developer persisted = developerRepository.findById(id).orElseThrow();
        assertThat(persisted.getName()).isEqualTo("Alice Patched");
        assertThat(persisted.getEmail()).isEqualTo("alice@example.com");
    }

    @Test
    void searchDevelopersBySkill_returnsMatchesOrEmptyList() throws Exception {
        createDeveloperViaApi("Alice", "alice@example.com", "[\"Java\", \"Spring Boot\"]");
        createDeveloperViaApi("Bob", "bob@example.com", "[\"Python\", \"Docker\"]");

        mockMvc.perform(get("/api/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Alice")));

        mockMvc.perform(get("/api/developers/search").param("skill", "Rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void unknownId_returns404_andDuplicateEmail_returns409() throws Exception {
        createDeveloperViaApi("Alice", "alice@example.com", "[\"Java\"]");
        long dev2 = createDeveloperViaApi("Bob", "bob@example.com", "[\"Go\"]");

        mockMvc.perform(get("/api/developers/99999"))
                .andExpect(status().isNotFound());

        String duplicateCreate = """
                {
                  "name": "Alice Clone",
                  "email": "ALICE@example.com"
                }
                """;
        mockMvc.perform(post("/api/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateCreate))
                .andExpect(status().isConflict());

        String duplicatePatch = """
                {
                  "email": "alice@example.com"
                }
                """;
        mockMvc.perform(patch("/api/developers/{id}", dev2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicatePatch))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\", \"email\": \"valid@example.com\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/developers/search").param("skill", "   "))
                .andExpect(status().isBadRequest());
    }

    private long createDeveloperViaApi(String name, String email, String skillsJsonArray) throws Exception {
        String payload = """
                {
                  "name": "%s",
                  "email": "%s",
                  "bio": "Initial bio",
                  "githubUrl": "https://github.com/default",
                  "skills": %s
                }
                """.formatted(name, email, skillsJsonArray);

        MvcResult result = mockMvc.perform(post("/api/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
