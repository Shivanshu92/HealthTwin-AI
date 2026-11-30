package com.healthtwinai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Value("${app.ml-service.base-url:http://localhost:8001}")
    private String mlServiceBaseUrl;

    @Value("${app.ml-service.timeout-seconds:10}")
    private int timeoutSeconds;

    @Bean
    public RestClient mlRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
        factory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        return RestClient.builder()
                .baseUrl(mlServiceBaseUrl)
                .requestFactory(factory)
                .build();
    }
}
