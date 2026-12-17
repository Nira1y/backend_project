package backend_project.demo.dto;

public record NutritionRequest(
        double caloriesPer100g,
        double quantityGrams
) {}