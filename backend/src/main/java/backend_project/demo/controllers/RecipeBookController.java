package backend_project.demo.controllers;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import backend_project.demo.service.CacheMetrics;
import java.lang.reflect.Method;

import backend_project.demo.dto.RecipeRequest;
import backend_project.demo.model.Recipe;
import backend_project.demo.service.RecipeBookService;
import backend_project.demo.service.RecipeEventService;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/recipes")
public class RecipeBookController {

    private final RecipeBookService recipeBookService;
    private final RecipeEventService recipeEventService;
    private final CacheMetrics cacheMetrics;

    public RecipeBookController(RecipeBookService recipeBookService, RecipeEventService recipeEventService, CacheMetrics cacheMetrics) {
        this.recipeBookService = recipeBookService;
        this.recipeEventService = recipeEventService;
        this.cacheMetrics = cacheMetrics;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {
        Recipe recipe = recipeBookService.getRecipeById(id);
        if (recipe == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(recipe);
    }

    @PostMapping()
    public ResponseEntity<Recipe> createRecipe(@Valid @RequestBody RecipeRequest recipeRequest, Authentication auth) {
        Recipe newRecipe = recipeBookService.createRecipe(recipeRequest, auth);
        return ResponseEntity.status(HttpStatus.CREATED).body(newRecipe);
    }

    @GetMapping()
    public ResponseEntity<List<Recipe>> getAllRecipes(
        @RequestParam(required = false) Integer limit,
        @RequestParam(required = false) Integer offset,
        @RequestParam(required = false) String author,
        @RequestParam(required = false) String q) throws NoSuchMethodException{

        Method method = RecipeBookService.class.getMethod(
                "getAllRecipes",
                Integer.class,
                Integer.class,
                String.class,
                String.class
        );

        boolean cacheHit = cacheMetrics.contains(
                recipeBookService, method, limit, offset, author, q
        );

        List<Recipe> recipes = recipeBookService.getAllRecipes(limit, offset, author, q);

        return ResponseEntity.ok()
                .header("X-Cache", cacheHit ? "HIT" : "MISS")
                .body(recipes);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Recipe> updateRecipe(@PathVariable Long id, @Valid @RequestBody RecipeRequest recipeRequest, Authentication auth){

        Recipe updatedRecipe = recipeBookService.updateRecipe(id, recipeRequest, auth);
        if(updatedRecipe == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedRecipe);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id, Authentication auth){
        boolean deleted = recipeBookService.deleteRecipe(id, auth);
        if(!deleted){

            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public List<Map<String, Object>> getStats(){
        return recipeBookService.getStats();
    }

    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events() {
        return recipeEventService.subscribe();
    }
}

