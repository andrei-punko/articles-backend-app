package by.andd3dfx.web;

import static org.hamcrest.CoreMatchers.is;
import static org.springframework.http.MediaType.TEXT_PLAIN;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

import by.andd3dfx.ArticlesBackendAppApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(classes = ArticlesBackendAppApplication.class)
@WebAppConfiguration
class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @BeforeEach
    public void setup() {
        mockMvc = webAppContextSetup(webApplicationContext)
            .build();
    }

    @Test
    public void unknownResourceReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/unknown"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status", is(404)))
            .andExpect(jsonPath("$.error", is("Not Found")))
            .andExpect(jsonPath("$.message", is("Resource not found")));
    }

    @Test
    public void unsupportedMethodReturns405() throws Exception {
        mockMvc.perform(put("/api/v1/articles/1"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.status", is(405)))
            .andExpect(jsonPath("$.error", is("Method Not Allowed")));
    }

    @Test
    public void unsupportedMediaTypeReturns415() throws Exception {
        mockMvc.perform(post("/api/v1/articles")
                .contentType(TEXT_PLAIN)
                .content("{}"))
            .andExpect(status().isUnsupportedMediaType())
            .andExpect(jsonPath("$.status", is(415)))
            .andExpect(jsonPath("$.error", is("Unsupported Media Type")));
    }

    @Test
    public void invalidSortReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/articles")
                .param("sort", "unknownProperty"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)))
            .andExpect(jsonPath("$.error", is("Bad Request")))
            .andExpect(jsonPath("$.message", is("Invalid sort parameter")));
    }
}
