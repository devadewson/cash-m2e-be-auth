package com.m2e.authetication.service.impl;

import com.m2e.authetication.consts.S2uAction;
import com.m2e.authetication.dto.mobile.validatesecretquestion.MobileValidateSecretQuestionRespDto;
import com.m2e.authetication.service.ApiClientCallService;
import com.m2e.authetication.service.MobileEndpointResolveService;
import com.m2e.authetication.util.UtilityFunctions;
import com.m2e.utils.jwtutils.dto.UserAndCorp;
import io.netty.channel.ConnectTimeoutException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Service
@Slf4j
public class MobileServiceImpl {
    @Autowired
    UtilityFunctions utilityFunctions;

    @Autowired
    ApiClientCallService apiClientCallService;

    @Autowired
    MobileEndpointResolveService mobileEndpointResolveService;

    protected static final String LOG_PREFIX = "[MobileService]";

    protected static final Marker MOBILE_MARKER = MarkerFactory.getMarker("MOBILE_SERVICE");

    public Boolean getCoolingPeriod(String userId, String corpId) {
        log.info(MOBILE_MARKER, "{} [getCoolingPeriod] [START] [Request: userId={}, corpId={}]", LOG_PREFIX, userId, corpId);

        JSONObject request = new JSONObject();
        request.put("corpId", corpId);
        request.put("userId", userId);

        UserAndCorp userAndCorp = new UserAndCorp(userId, corpId, corpId);
        String url = mobileEndpointResolveService.resolveMobileUrl(S2uAction.COOLING_PERIOD, userAndCorp);

        return callMobileService(url, request.toString(), Boolean.class).block();
    }

    @SneakyThrows
    private <T, R> Mono<R> callMobileService(String url, T requestBody, Class<R> responseType) {
        log.info(MOBILE_MARKER, "{} [callMobileService] [START] [URL: {}] [RequestBody: {}]",
                LOG_PREFIX, url, requestBody);

        HttpHeaders headers = utilityFunctions.getMobileHeaders(requestBody);
        long startTime = System.currentTimeMillis();

        return apiClientCallService.sendPostRequest(url, requestBody, headers, responseType)
                .doOnSuccess(res -> {
                    if (res == null) {
                        log.warn(MOBILE_MARKER, "{} [callMobileService] [SUCCESS] [No Response Body Returned]", LOG_PREFIX);
                    } else {
                        log.info(MOBILE_MARKER, "{} [callMobileService] [SUCCESS] [Response: {}]", LOG_PREFIX, res);
                    }
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn(MOBILE_MARKER, "{} [callMobileService] [EMPTY] [No response body returned from {}]", LOG_PREFIX, url);
                    return Mono.empty();
                }))
                .doOnTerminate(() ->
                        log.info(MOBILE_MARKER, "{} [callMobileService] [END] [Duration: {} ms]", LOG_PREFIX, (System.currentTimeMillis() - startTime))
                )
                .onErrorResume(e -> handleMobileFailure(e, requestBody, responseType));
    }

    private <R> Mono<R> handleMobileFailure(Throwable e, Object requestBody, Class<R> responseType) {
        R defaultResponse = getDefaultResponse(responseType);

        if (e instanceof WebClientResponseException webClientEx) {
            log.error(MOBILE_MARKER, "{} [handleMobileFailure] [WebClient ERROR] [Status={} Message={}] [RequestBody: {}]",
                    LOG_PREFIX, webClientEx.getStatusCode(), webClientEx.getMessage(), requestBody);

            if (webClientEx.getStatusCode().is5xxServerError()) {
                return defaultResponse != null ? Mono.just(defaultResponse) : Mono.empty();
            }
            return Mono.error(webClientEx);

        } else if (e instanceof DecodingException decodingEx) {
            log.error(MOBILE_MARKER, "{} [handleMobileFailure] [DECODING ERROR] [Message={}] [RequestBody: {}]",
                    LOG_PREFIX, decodingEx.getMessage(), requestBody);
            return defaultResponse != null ? Mono.just(defaultResponse) : Mono.empty();

        } else if (e instanceof ConnectTimeoutException timeoutEx) {
            log.error(MOBILE_MARKER, "{} [handleMobileFailure] [TIMEOUT ERROR] [Message={}] [RequestBody: {}]",
                    LOG_PREFIX, timeoutEx.getMessage(), requestBody);
            return defaultResponse != null ? Mono.just(defaultResponse) : Mono.empty();

        } else {
            log.error(MOBILE_MARKER, "{} [handleMobileFailure] [UNKNOWN ERROR] [Type={}] [Message={}] [RequestBody: {}]",
                    LOG_PREFIX, e.getClass().getName(), e.getMessage(), requestBody);
            return Mono.error(e);
        }
    }

    private <R> R getDefaultResponse(Class<R> responseType) {
        log.info(MOBILE_MARKER, "{} [getDefaultResponse] [START] [responseType={}]", LOG_PREFIX, responseType.getSimpleName());

        if (responseType.equals(MobileValidateSecretQuestionRespDto.class)) {
            return responseType.cast(MobileValidateSecretQuestionRespDto.DEFAULT_INSTANCE);
        }

        // For void or unknown types, return null safely
        if (responseType == Void.class || responseType == void.class) {
            return null;
        }

        try {
            return responseType.getDeclaredConstructor().newInstance();
        } catch (Exception ex) {
            log.warn(MOBILE_MARKER, "{} [getDefaultResponse] [WARN] [Unable to create default instance for {}]", LOG_PREFIX, responseType.getSimpleName());
            return null;
        }
    }
}
