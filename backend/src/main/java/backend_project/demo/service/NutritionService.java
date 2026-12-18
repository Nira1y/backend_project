package backend_project.demo.service;

import backend_project.demo.dto.NutritionRequest;
import backend_project.demo.dto.NutritionResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NutritionService {

    private final RestClient restClient;

    public NutritionService(@Value("${nutrition.service.url}") String serviceUrl){
        this.restClient = RestClient.builder().baseUrl(serviceUrl).build();
    }

    public NutritionResponse calculate(NutritionRequest request){
        try {
            return restClient.post()
                    .uri("/nutrition/calculate")
                    .body(request)
                    .retrieve()
                    .body(NutritionResponse.class);

        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Nutrition service is unavailable"
            );
        }
    }
}