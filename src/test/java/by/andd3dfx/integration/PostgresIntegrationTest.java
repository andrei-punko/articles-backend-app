package by.andd3dfx.integration;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import by.andd3dfx.ArticlesBackendAppApplication;
import by.andd3dfx.dto.ArticleDto;
import by.andd3dfx.dto.ArticleUpdateDto;
import by.andd3dfx.dto.AuthorDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Connection;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = ArticlesBackendAppApplication.class)
@AutoConfigureMockMvc
@Testcontainers
class PostgresIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void registerDataSourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.PostgreSQLDialect");
    }

    @Autowired
    private DataSource dataSource;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void connectsToPostgresDatabase() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName(), is("PostgreSQL"));
        }
    }

    @Test
    void flywayMigrationsAndArticleCrudWorkOnPostgres() throws Exception {
        mockMvc.perform(get("/api/v1/authors"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(11)));

        mockMvc.perform(get("/api/v1/articles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements", is(10)));

        String longText = "Integration test text ".repeat(20);
        ArticleDto newArticle = new ArticleDto();
        newArticle.setTitle("Postgres article");
        newArticle.setSummary("Created on PostgreSQL");
        newArticle.setText(longText);
        AuthorDto author = new AuthorDto();
        author.setId(1L);
        newArticle.setAuthor(author);

        MvcResult createResult = mockMvc.perform(post("/api/v1/articles")
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newArticle)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title", is("Postgres article")))
            .andReturn();
        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long articleId = created.get("id").asLong();

        mockMvc.perform(get("/api/v1/articles/{id}", articleId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.author.id", is(1)));

        ArticleUpdateDto update = new ArticleUpdateDto();
        update.setTitle("Updated on PostgreSQL");
        mockMvc.perform(patch("/api/v1/articles/{id}", articleId)
                .contentType(APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/articles/{id}", articleId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title", is("Updated on PostgreSQL")));

        mockMvc.perform(delete("/api/v1/articles/{id}", articleId))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/articles/{id}", articleId))
            .andExpect(status().isNotFound());
    }
}
