package backend_project.demo.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RecipeEventPublisher {

    private static final String STREAM = "recipe-events";

    private final StringRedisTemplate redisTemplate;

    public RecipeEventPublisher(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void publish(String eventType, Long recipeId, String title, String author) {
        Map<String, String> event = new HashMap<>();

        event.put("event", eventType);
        event.put("recipeId", String.valueOf(recipeId));
        event.put("title", title != null ? title : "");
        event.put("author", author != null ? author : "");

        MapRecord<String, String, String> record =
                StreamRecords.newRecord()
                        .in(STREAM)
                        .ofMap(event);

        redisTemplate.opsForStream().add(record);

        System.out.println(
                "Published event: " + eventType
                        + ", recipeId: " + recipeId
        );
    }
}
