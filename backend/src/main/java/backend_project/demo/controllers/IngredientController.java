package backend_project.demo.controllers;
import backend_project.demo.dto.IngredientRequest;
import backend_project.demo.dto.NutritionRequest;
import backend_project.demo.dto.NutritionResponse;
import backend_project.demo.model.Ingredient;
import backend_project.demo.service.IngredientService;
import backend_project.demo.service.NutritionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController 
@RequestMapping("api/recipes/{recipeId}/ingredients")
public class IngredientController {
    private final IngredientService ingredientService;
    public final NutritionService nutritionService;

    public IngredientController(IngredientService ingredientService, NutritionService nutritionService) {
        this.ingredientService = ingredientService;
        this.nutritionService = nutritionService;
    }

    @PostMapping
    public ResponseEntity<Ingredient> create(@PathVariable Long recipeId, @Valid @RequestBody IngredientRequest request, Authentication auth){
        Ingredient created = ingredientService.addIngredient(recipeId, request, auth);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<Ingredient> list(@PathVariable Long recipeId){
        return ingredientService.getIngredientsByRecipeId(recipeId);
    }

    @PutMapping("/{ingredientId}")
    public ResponseEntity<Ingredient> update(@PathVariable Long recipeId, @PathVariable Long ingredientId, @Valid @RequestBody IngredientRequest request, Authentication auth) {

        Ingredient updated = ingredientService.updateIngredient(
                recipeId, ingredientId, request, auth);

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<Boolean> delete(@PathVariable Long recipeId, @PathVariable Long ingredientId, Authentication auth) {

        boolean deleted = ingredientService.deleteIngredient(recipeId, ingredientId, auth);

        return ResponseEntity.ok(deleted);
    }

    @GetMapping("/{ingredientId}/nutrition")
    public NutritionResponse calculateNutrition(
            @PathVariable Long recipeId,
            @PathVariable Long ingredientId
    ) {
        Ingredient ingredient = ingredientService.getIngredient(recipeId, ingredientId);

        return nutritionService.calculate(
                new NutritionRequest(
                        ingredient.calories(),
                        ingredient.quantity()
                )
        );
    }
}
