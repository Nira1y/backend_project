package backend_project.recipe_consumer;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;

import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.connection.stream.StreamReadOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RecipeEventConsumer {

    private static final String STREAM = "recipe-events";
    private static final String GROUP = "recipe-consumers";
    private static final String CONSUMER = "recipe-consumer-1";

    private final StringRedisTemplate redisTemplate;

    public RecipeEventConsumer(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void initialize() {
        StreamOperations<String, String, String> stream =
                redisTemplate.opsForStream();

        if (!Boolean.TRUE.equals(redisTemplate.hasKey(STREAM))) {
            stream.add(STREAM, Map.of(
            "event", "system.init"
            ));
        }
        
        try {
            stream.createGroup(
                    STREAM,
                    ReadOffset.from("0"),
                    GROUP
            );
        } catch (RedisSystemException exception) {

        }
    }

    @SuppressWarnings("unchecked")
    @Scheduled(fixedDelay = 1000)
    public void readEvents() {
        StreamOperations<String, String, String> stream =
                redisTemplate.opsForStream();

        List<MapRecord<String, String, String>> records =
                stream.read(
                        Consumer.from(GROUP, CONSUMER),
                        StreamReadOptions.empty()
                                .count(10)
                                .block(Duration.ofSeconds(1)),
                        StreamOffset.create(
                                STREAM,
                                ReadOffset.lastConsumed()
                        )
                );

        if (records == null || records.isEmpty()) {
            return;
        }

        for (MapRecord<String, String, String> record : records) {
            try {
                processEvent(record.getValue());

                stream.acknowledge(
                        STREAM,
                        GROUP,
                        record.getId()
                );

            } catch (Exception exception) {
                System.err.println(
                        "Failed to process event "
                                + record.getId()
                                + ": "
                                + exception.getMessage()
                );
            }
        }
    }

    private void processEvent(Map<String, String> event) {
        String eventType = event.get("event");

        if ("system.init".equals(eventType)) {
            return;
        }

        System.out.println("Received recipe event:");
        System.out.println("Event: " + eventType);
        System.out.println("Recipe ID: " + event.get("recipeId"));
        System.out.println("Title: " + event.get("title"));
        System.out.println("Author: " + event.get("author"));
        System.out.println("--------------------------------");
    }
}
