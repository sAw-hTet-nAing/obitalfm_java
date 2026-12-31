package com.saw.orbitalfm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "rapidapi")
public class RapidApiProperties {
    private String key;
    private String host;
    private String baseUrl;
    private long rateLimitDelayMs = 250;
}
