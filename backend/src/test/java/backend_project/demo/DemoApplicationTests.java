package backend_project.demo;

import backend_project.demo.dto.RecipeRequest;
import backend_project.demo.model.Recipe;
import backend_project.demo.security.JwtService;
import backend_project.demo.service.RecipeBookService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private RecipeBookService recipeBookService;

    @Test
    void createRecipeReturns201() throws Exception {
        RecipeRequest request = new RecipeRequest(
                "Test recipe", "Test author", 30, 2
        );

        Recipe recipe = new Recipe(
                1L, "Test recipe", "Test author",
                1L, 30, 2, List.of()
        );

        when(recipeBookService.createRecipe(any(), any()))
                .thenReturn(recipe);

        String token = jwtService.generate("test-user", "USER");

        mockMvc.perform(post("/api/recipes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test recipe"));
    }

    @Test
    void missingRecipeReturns404() throws Exception {
        when(recipeBookService.getRecipeById(999L)).thenReturn(null);

        mockMvc.perform(get("/api/recipes/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createRecipeWithoutTokenReturns401() throws Exception {
        RecipeRequest request = new RecipeRequest(
                "Test recipe", "Test author", 30, 2
        );

        mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
