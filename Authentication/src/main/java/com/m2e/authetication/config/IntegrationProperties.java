package com.m2e.authetication.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.m2e.authetication.dto.integration.RESTDto;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "m2e.integration")
public class IntegrationProperties {
    private ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private ModelMapper modelMapper;
    private Map<String, Map<String, Object>> rest;
    private Map<String, RESTDto> restMap = new HashMap<>();

    public RESTDto getRestUrl(String productName) {
        return restMap.get(productName);
    }

    @PostConstruct
    public void init() {
        rest.forEach((productName, dto)->{
            restMap.put(productName, modelMapper.map(dto, RESTDto.class));
        });
    }
}
