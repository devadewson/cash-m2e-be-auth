package com.m2e.authetication.dto.mobile;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "mobile")
public class MobileConfig {
    private MobileEndpointDTO convergence;
    private MobileEndpointDTO bau;
}
