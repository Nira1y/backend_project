package backend_project.demo.service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import backend_project.demo.dto.IngredientRequest;
import backend_project.demo.exception.DuplicateIngredientException;
import backend_project.demo.mapper.IngredientMapper;
import backend_project.demo.model.Ingredient;
import backend_project.demo.model.IngredientEntity;
import backend_project.demo.model.RecipeEntity;
import backend_project.demo.repository.IngredientRepository;
import backend_project.demo.repository.RecipeRepository;
import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

@Service
public class IngredientService {
    private final IngredientRepository ingredientRepository;
    private final RecipeRepository recipeRepository;
    private final IngredientMapper ingredientMapper;
    private final RecipeEventService recipeEventService;

    public IngredientService(IngredientRepository ingredientRepository, RecipeRepository recipeRepository, IngredientMapper ingredientMapper, RecipeEventService recipeEventService){
        this.ingredientRepository = ingredientRepository;
        this.recipeRepository = recipeRepository;
        this.ingredientMapper = ingredientMapper;
        this.recipeEventService = recipeEventService;
    }

    @Transactional 
    public Ingredient addIngredient(Long recipeId, IngredientRequest request, Authentication auth){
        RecipeEntity recipe = recipeRepository.findById(recipeId)
            .orElseThrow(() -> new NoSuchElementException("Recipe with id " + recipeId + " not found"));;
        
        boolean isOwner = recipe.getOwner().getUsername().equals(auth.getName());
        boolean isAdmin = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "you are not the owner or admin");
        }

        if(ingredientRepository.existsByRecipeIdAndNameIgnoreCase(recipeId, request.name())){
            throw new DuplicateIngredientException("Ingredient with name '" + request.name() + "' already exists in this recipe");
        }
        IngredientEntity entity = ingredientMapper.toEntity(request);
        entity.setRecipe(recipe);
        IngredientEntity saved = ingredientRepository.save(entity);
        Ingredient createdIngredient = ingredientMapper.toDTO(saved);

        Map<String, Object> eventData = Map.of(
            "recipeId", recipeId,
            "ingredient", createdIngredient
        );

        recipeEventService.publish("ingredient-created", eventData);
        return createdIngredient;
    }

    public List<Ingredient> getIngredientsByRecipeId(Long recipeId) {
        if (!recipeRepository.existsById(recipeId)) {
            throw new NoSuchElementException("Recipe with id " + recipeId + " not found");
        }
        
        return ingredientRepository.findByRecipeId(recipeId).stream()
                .map(ingredientMapper::toDTO)
                .toList();
    }

    @Transactional
    public Ingredient updateIngredient(Long recipeId, Long ingredientId, IngredientRequest request, Authentication auth){
        RecipeEntity recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Recipe with id " + recipeId + " not found"));

        boolean isOwner = recipe.getOwner().getUsername().equals(auth.getName());
        boolean isAdmin = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "you are not the owner or admin");
        }

        IngredientEntity ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new NoSuchElementException(
                        "ingredient with id " + ingredientId + " not found"));

        if (!ingredient.getRecipe().getId().equals(recipeId)) {
            throw new NoSuchElementException(
                    "ingredient with id " + ingredientId + " not found in this recipe");
        }

        if (ingredientRepository.existsByRecipeIdAndNameIgnoreCaseAndIdNot(
                recipeId, request.name(), ingredientId)) {
            throw new DuplicateIngredientException(
                    "ingredient with name '" + request.name() + "' already exists in this recipe");
        }

        ingredient.setName(request.name());
        ingredient.setQuantity(request.quantity());
        ingredient.setCalories(request.calories());

        IngredientEntity saved = ingredientRepository.save(ingredient);
        return ingredientMapper.toDTO(saved);
    }

    @Transactional
    public boolean deleteIngredient(Long recipeId, Long ingredientId, Authentication auth){
        RecipeEntity recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Recipe with id " + recipeId + " not found"));

        boolean isOwner = recipe.getOwner().getUsername().equals(auth.getName());
        boolean isAdmin = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "you are not the owner or admin");
        }

        IngredientEntity ingredient = ingredientRepository.findById(ingredientId)
            .orElseThrow(() -> new NoSuchElementException("ingredient with id " + ingredientId + "not found"));
        
        if (!ingredient.getRecipe().getId().equals(recipeId)){
            throw new NoSuchElementException("ingredient with id" + ingredientId + "not found in this recipe");
        }  

        ingredientRepository.delete(ingredient);
        return true;
    }

    public Ingredient getIngredient(Long recipeId, Long ingredientId) {
        if (!recipeRepository.existsById(recipeId)) {
            throw new NoSuchElementException(
                    "Recipe with id " + recipeId + " not found"
            );
        }

        IngredientEntity ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Ingredient with id " + ingredientId + " not found"
                ));

        if (!ingredient.getRecipe().getId().equals(recipeId)) {
            throw new NoSuchElementException(
                    "Ingredient with id " + ingredientId + " not found in this recipe"
            );
        }

        return ingredientMapper.toDTO(ingredient);
    }
}
