package backend_project.nutrition_service;

public record NutritionRequest (
    double caloriesPer100g,
    double quantityGrams
) {}
