package com.m2e.authetication.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@ConditionalOnProperty(name = "m2e.implementation", havingValue = "performance-test")
@Service
@Slf4j
public class MockMobileServiceImpl {

    private static final String LOG_PREFIX = "[MockMobileService]";

    private static final Marker MOBILE_MARKER = MarkerFactory.getMarker("MOCK_MOBILE_SERVICE");

    public Boolean getCoolingPeriod(String userId, String corpId) {
        log.info(MOBILE_MARKER, "{} [getCoolingPeriod] [START] [Request: userId={}, corpId={}]", LOG_PREFIX, userId, corpId);
        return false;
    }
}
