package com.m2e.authetication.service;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class ApiClientCallService {

    @Autowired
    @Qualifier("authWebClient")
    WebClient webClient;

    private static final String LOG_PREFIX = "[ApiClientCallService]";

    private static final Marker API_CLIENT_CALL_MARKER = MarkerFactory.getMarker("API_CLIENT_CALL_SERVICE");

    public <T, R> Mono<R> sendPostRequest(String url, T requestBody, HttpHeaders headers, Class<R> responseType) {
        log.info(API_CLIENT_CALL_MARKER, "{} [sendPostRequest] [START] [headers={}]", LOG_PREFIX, headers);

        return webClient.post()
                .uri(url)
                .headers(httpHeaders -> httpHeaders.addAll(headers))
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(responseType)
                .doOnError(e -> log.error(API_CLIENT_CALL_MARKER, "{} [sendPostRequest] [ERROR] [Message: {}]", LOG_PREFIX, e.getMessage()));
    }
}
