package backend_project.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import backend_project.demo.dto.RecipeRequest;
import backend_project.demo.mapper.RecipeMapper;
import backend_project.demo.model.Recipe;
import backend_project.demo.model.RecipeEntity;
import backend_project.demo.model.UserEntity;
import backend_project.demo.repository.IngredientRepository;
import backend_project.demo.repository.RecipeRepository;
import backend_project.demo.repository.UserRepository;


@Service
public class RecipeBookService {
    private final RecipeRepository recipeRepository;
    private final RecipeMapper recipeMapper;
    private final UserRepository userRepository;
    private final IngredientRepository ingredientRepository;
    private final RecipeEventService recipeEventService;
    private final RecipeEventPublisher recipeEventPublisher;

    public RecipeBookService(RecipeRepository recipeRepository, RecipeMapper recipeMapper, IngredientRepository ingredientRepository, UserRepository userRepository, RecipeEventService recipeEventService, RecipeEventPublisher recipeEventPublisher) {
        this.recipeRepository = recipeRepository;
        this.recipeMapper = recipeMapper;
        this.ingredientRepository = ingredientRepository;
        this.userRepository = userRepository;
        this.recipeEventService = recipeEventService;
        this.recipeEventPublisher = recipeEventPublisher;
    }

    public Recipe getRecipeById(Long id) {
        return recipeRepository.findById(id)
                .map(recipeMapper::toDTO)
                .orElse(null);
    }

    @Cacheable(value = "recipes", keyGenerator = "recipeCacheKeyGenerator")
    public List<Recipe> getAllRecipes(Integer limit, Integer offset, String author, String q){
        List<RecipeEntity> entities;

        if (q != null && !q.isBlank()){
        entities = recipeRepository.findByTitleContainingIgnoreCase(q);
        } 

        else if(author != null && !author.isBlank()){
            entities = recipeRepository.findByAuthor(author);
        }
        else{
            entities = recipeRepository.findAll();
        }
        
        List<Recipe> recipes = entities.stream()
                .map(recipeMapper::toDTO)
                .toList();
        
        int start = offset != null ? offset : 0;
        if(start >= recipes.size()) return new ArrayList<>();
        int end = limit != null ? start + limit : recipes.size();
        if(end > recipes.size()) end = recipes.size();
        return new ArrayList<>(recipes.subList(start, end));
        
    } 

    @CacheEvict(value = "recipes", allEntries = true)
    public Recipe createRecipe(RecipeRequest request, Authentication auth){
        UserEntity owner = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "user not found"));
        RecipeEntity entity = recipeMapper.toEntity(request, owner);
        RecipeEntity savedEntity = recipeRepository.save(entity);

        Recipe createdRecipe = recipeMapper.toDTO(savedEntity);
        recipeEventService.publish("recipe-created", createdRecipe);
        recipeEventPublisher.publish(
            "recipe.created",
            createdRecipe.id(),
            createdRecipe.title(),
            createdRecipe.author()
        );
        return createdRecipe;
    }

    @CacheEvict(value = "recipes", allEntries = true)
    public Recipe updateRecipe(Long id, RecipeRequest request, Authentication auth) {
        return recipeRepository.findById(id)
            .map(existingEntity -> {
                boolean isOwner = existingEntity.getOwner().getUsername().equals(auth.getName());
                boolean isAdmin = auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

                if (!isOwner && !isAdmin) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "you are not the owner or admin");
                }
                
                existingEntity.setTitle(request.title());
                existingEntity.setAuthor(request.author());
                existingEntity.setCookingTimeMinutes(request.cookingTimeMinutes());
                existingEntity.setServings(request.servings());

                RecipeEntity saved = recipeRepository.save(existingEntity);
                Recipe updatedRecipe = recipeMapper.toDTO(saved);

                recipeEventService.publish("recipe-updated", updatedRecipe);
                recipeEventPublisher.publish(
                    "recipe.updated",
                    updatedRecipe.id(),
                    updatedRecipe.title(),
                    updatedRecipe.author()
                );
                return updatedRecipe;
            })
            .orElse(null);
    }
    
    @CacheEvict(value = "recipes", allEntries = true)
    public boolean deleteRecipe(Long id, Authentication auth){
        boolean isAdmin = auth.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!recipeRepository.existsById(id)){
            return false;
        }

        RecipeEntity existingEntity = recipeRepository.findById(id).orElseThrow();
        if (!existingEntity.getOwner().getUsername().equals(auth.getName()) && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "you are not the owner or admin");
        }
        
        Long deletedId = existingEntity.getId();
        recipeRepository.deleteById(id);
        recipeEventService.publish("recipe-deleted", deletedId);
        recipeEventPublisher.publish(
            "recipe.deleted",
            deletedId,
            existingEntity.getTitle(),
            existingEntity.getAuthor()
        );
        return true;
    }

    public List<Map<String, Object>> getStats(){
        List<Object[]> results = ingredientRepository.getRecipeStats();
        return results.stream().map(row -> Map.of(
            "title", row[0],
            "ingredientsCount", row[1],
            "totalCalories", row[2],
            "averageCalories", row[3]
        )).toList();
    }
}
