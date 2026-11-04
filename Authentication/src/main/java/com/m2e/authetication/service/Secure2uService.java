package com.m2e.authetication.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.m2e.authetication.consts.BizErrorCode;
import com.m2e.authetication.dto.common.ApiResponse;
import com.m2e.authetication.dto.s2u.S2UBaseRespDto;
import com.m2e.authetication.dto.s2u.generatepush.GeneratePushReqDto;
import com.m2e.authetication.dto.s2u.generatepush.GeneratePushRespDto;
import com.m2e.authetication.util.UtilityFunctions;
import io.netty.channel.ConnectTimeoutException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
@Slf4j
@RequiredArgsConstructor
public class Secure2uService {

    @Value("${m2e.secure2u.rest.generate-push.url}")
    private String s2uGeneratePush;

    private final UtilityFunctions utilityFunctions;
    private final ApiClientCallService apiClientCallService;
    private final ObjectMapper objectMapper;

    private static final String LOG_PREFIX = "[Secure2uService]";
    private static final Marker SECURE2U_MARKER = MarkerFactory.getMarker("SECURE2U_SERVICE");

    public S2UBaseRespDto callGeneratePush(String auth, String country) {
        log.info(SECURE2U_MARKER, "{} [callGeneratePush] [START] [Request: country={}]", LOG_PREFIX, country);

        GeneratePushReqDto request = new GeneratePushReqDto(country, null);

        try {
            ApiResponse rawResponse = callSecure2uService(s2uGeneratePush, request, ApiResponse.class, auth).block();

            // Validate response header
            if (rawResponse == null || rawResponse.getMsgHeader() == null) {
                log.error(SECURE2U_MARKER, "{} [callGeneratePush] [EMPTY RESPONSE OR HEADER]", LOG_PREFIX);
                return createMockGeneratePushRespDto();
            }

            boolean isCfoAuthError = BizErrorCode.CFOAUTH1001.getValue()
                    .equals(rawResponse.getMsgHeader().getResponseCode());

            if (!isCfoAuthError) {
                log.error(SECURE2U_MARKER, "{} [callGeneratePush] [NON-CFOAUTH1001 RESPONSE] code={}",
                        LOG_PREFIX, rawResponse.getMsgHeader().getResponseCode());
                return createMockGeneratePushRespDto();
            }

            // Deserialize into polymorphic DTO
            try {
                S2UBaseRespDto dto = objectMapper.convertValue(rawResponse.getMsgBody(), S2UBaseRespDto.class);
                return dto != null ? dto : createMockGeneratePushRespDto();
            } catch (IllegalArgumentException e) {
                log.error(SECURE2U_MARKER, "{} [callGeneratePush] [DESERIALIZATION FAILED]", LOG_PREFIX, e);
                return createMockGeneratePushRespDto();
            }
        } catch (Exception e) {
            log.warn(SECURE2U_MARKER, "{} [callGeneratePush] [FAILED - USING MOCK RESPONSE] error={}", LOG_PREFIX, e.getMessage());
            return createMockGeneratePushRespDto();
        }
    }

    private GeneratePushRespDto createMockGeneratePushRespDto() {
        GeneratePushRespDto mock = new GeneratePushRespDto();
        mock.setId("MOCK_PUSH_ID_12345");
        mock.setPush("SUCCESS");
        mock.setMdipAvailability(true);
        return mock;
    }

    @SneakyThrows
    private <T, R> Mono<R> callSecure2uService(String url, T requestBody, Class<R> responseType, String bearerToken) {
        log.info(SECURE2U_MARKER, "{} [callSecure2uService] [START] [URL: {}] [RequestBody: {}]", LOG_PREFIX, url, requestBody);

        HttpHeaders headers = utilityFunctions.getHeaders(requestBody, bearerToken);
        long startTime = System.currentTimeMillis();

        return apiClientCallService.sendPostRequest(url, requestBody, headers, responseType)
                .doOnSuccess(res -> log.info(SECURE2U_MARKER,
                        "{} [callSecure2uService] [SUCCESS] [Response: {}]", LOG_PREFIX, res))
                .doOnTerminate(() -> log.info(SECURE2U_MARKER, "{} [callSecure2uService] [END] [Duration: {} ms]", LOG_PREFIX, (System.currentTimeMillis() - startTime)))
                .onErrorResume(e -> handleSecure2uFailure(e, requestBody, responseType));
    }

    private <T, R> Mono<R> handleSecure2uFailure(Throwable e, T requestBody, Class<R> responseType) {
        if (e instanceof WebClientResponseException webClientEx) {
            log.error(SECURE2U_MARKER,
                    "{} [handleSecure2uFailure] [WebClient ERROR] [Status={} Message={}] [RequestBody: {}]",
                    LOG_PREFIX, webClientEx.getStatusCode(), webClientEx.getMessage(), requestBody);

            return Mono.justOrEmpty(getDefaultResponse(responseType));

        } else if (e instanceof DecodingException decodingEx) {
            log.error(SECURE2U_MARKER, "{} [handleSecure2uFailure] [DECODING ERROR] [Message={}] [RequestBody: {}]", LOG_PREFIX, decodingEx.getMessage(), requestBody);
            return Mono.justOrEmpty(getDefaultResponse(responseType));

        } else if (e instanceof ConnectTimeoutException timeoutEx) {
            log.error(SECURE2U_MARKER, "{} [handleSecure2uFailure] [TIMEOUT ERROR] [Message={}] [RequestBody: {}]", LOG_PREFIX, timeoutEx.getMessage(), requestBody);
            return Mono.justOrEmpty(getDefaultResponse(responseType));

        } else {
            log.error(SECURE2U_MARKER, "{} [handleSecure2uFailure] [UNKNOWN ERROR] [Type={}] [Message={}] [RequestBody: {}]", LOG_PREFIX, e.getClass().getName(), e.getMessage(), requestBody);
            return Mono.justOrEmpty(getDefaultResponse(responseType));
        }
    }

    private <R> R getDefaultResponse(Class<R> responseType) {
        log.info(SECURE2U_MARKER, "{} [getDefaultResponse] [START] [responseType={}]", LOG_PREFIX, responseType.getSimpleName());

        if (responseType.equals(GeneratePushRespDto.class)) {
            return responseType.cast(GeneratePushRespDto.DEFAULT_INSTANCE);
        }

        return null;
    }

}
