
package com.examguard.system;

import org.apache.kafka.clients.admin.AdminClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/system")
public class SystemHealthController {

    private final DataSource dataSource;
    private final ObjectProvider<RedisConnectionFactory> redisFactoryProvider;

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String kafkaBootstrapServers;

    @Value("${examguard.ai.health-url:http://127.0.0.1:8002/health}")
    private String aiHealthUrl;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public SystemHealthController(
            DataSource dataSource,
            ObjectProvider<RedisConnectionFactory> redisFactoryProvider) {
        this.dataSource = dataSource;
        this.redisFactoryProvider = redisFactoryProvider;
    }

    @GetMapping("/health")
    public Map<String, String> getSystemHealth() {

        Map<String, String> health = new LinkedHashMap<>();
        health.put("backend", "UP");

        // MySQL
        try (Connection connection = dataSource.getConnection()) {
            health.put("database", connection.isValid(3) ? "UP" : "DOWN");
        } catch (Exception e) {
            health.put("database", "DOWN");
            System.err.println("Database health check failed: " + e.getMessage());
        }

        // Redis
        RedisConnectionFactory redisFactory =
                redisFactoryProvider.getIfAvailable();

        if (redisFactory == null) {
            health.put("redis", "DOWN");
        } else {
            try (RedisConnection connection = redisFactory.getConnection()) {
                health.put(
                        "redis",
                        "PONG".equalsIgnoreCase(connection.ping()) ? "UP" : "DOWN"
                );
            } catch (Exception e) {
                health.put("redis", "DOWN");
                System.err.println("Redis health check failed: " + e.getMessage());
            }
        }

        // Kafka
        Properties kafkaProperties = new Properties();
        kafkaProperties.put("bootstrap.servers", kafkaBootstrapServers);
        kafkaProperties.put("request.timeout.ms", "3000");
        kafkaProperties.put("default.api.timeout.ms", "3000");

        try (AdminClient adminClient = AdminClient.create(kafkaProperties)) {
            boolean available = !adminClient.describeCluster()
                    .nodes()
                    .get(4, TimeUnit.SECONDS)
                    .isEmpty();

            health.put("kafka", available ? "UP" : "DOWN");
        } catch (Exception e) {
            health.put("kafka", "DOWN");
            System.err.println("Kafka health check failed: " + e.getMessage());
        }

        // FastAPI AI Service
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(aiHealthUrl))
                    .timeout(Duration.ofSeconds(4))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            boolean aiIsUp = response.statusCode() == 200
                    && response.body().contains("\"status\":\"UP\"");

            health.put("aiService", aiIsUp ? "UP" : "DOWN");

        } catch (Exception e) {
            health.put("aiService", "DOWN");
            System.err.println("AI service health check failed: " + e.getMessage());
        }

        return health;
    }
}
