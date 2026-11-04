package com.m2e.authetication.config;

import com.m2e.authetication.dto.mobile.MobileConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MobileConfig.class)
public class MobileConfigRegistrar {
}
