package com.m2e.authetication.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AuthenticationWebClientConfig {
    @Bean(name = "authWebClient")
    public WebClient authWebClient(WebClient.Builder builder) {
        return builder.build();
    }
}
