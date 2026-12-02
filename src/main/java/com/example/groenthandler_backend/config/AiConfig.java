package com.example.groenthandler_backend.config;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class AiConfig {

    @Bean
    public RestClient openAiRestClient(
            @Value("${openai.api.key}") String apiKey,
            @Value("${openai.api.url}") String apiUrl) {

        return RestClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION,
                        "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE)
                .requestInterceptor((request, body, execution) -> {

                    System.out.println("Request URL: " + request.getURI());

                    return execution.execute(request, body);
                })
                .build();
    }
}
