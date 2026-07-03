package com.garden.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "garden")
public class GardenProperties {

    private Jwt jwt = new Jwt();
    private Minio minio = new Minio();
    private Ai ai = new Ai();

    @Data
    public static class Jwt {
        private String secret;
        private long accessExpiration;
        private long refreshExpiration;
    }

    @Data
    public static class Minio {
        private String endpoint;
        private String accessKey;
        private String secretKey;
        private String bucketName;
    }

    @Data
    public static class Ai {
        private String apiKey;
        private String baseUrl;
        private String chatModel;
        private String embeddingModel;
        private int embeddingDimensions = 1536;
        private int dailyLimit = 50;
    }
}
