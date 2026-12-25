package backend_project.nutrition_service;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/nutrition")
public class NutritionController {

    @PostMapping("/calculate")
    public NutritionResponse calculate(@RequestBody NutritionRequest request) {
        double totalCalories =
                request.caloriesPer100g() * request.quantityGrams() / 100;

        return new NutritionResponse(totalCalories);
    }
}