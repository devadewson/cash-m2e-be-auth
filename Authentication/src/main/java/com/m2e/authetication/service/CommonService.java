package com.m2e.authetication.service;


import com.m2e.authetication.dto.login.ApplicationListRespDto;
import com.m2e.utils.jwtutils.dto.UserAndCorp;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.m2e.authetication.dto.mobile.usersecretquestion.SecretQuestionApiResponse;
import com.m2e.authetication.dto.mobile.validatesecretquestion.CommonValidateSecretQuestionRespDto;
import com.m2e.authetication.dto.secretquestion.SecretQuestionHeaderResp;
import com.m2e.authetication.util.UtilityFunctions;
import com.m2e.model.sso.base.CorpUser;

import io.netty.channel.ConnectTimeoutException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class CommonService {

    @Value("${common.applicationlist.url}")
    private String getApplicationListURL;

    @Autowired
    UtilityFunctions utilityFunctions;

    @Autowired
    ApiClientCallService apiClientCallService;

    private static final String LOG_PREFIX = "[CommonService]";
    private static final Marker COMMON_MARKER = MarkerFactory.getMarker("COMMON_SERVICE");

    public ApplicationListRespDto getApplicationList(final CorpUser corpUser) {
        try {
            log.info(COMMON_MARKER, "{} [getApplicationList] [START] [Request: userId={}, corpId={}]",
                    LOG_PREFIX, corpUser.getUserId(), corpUser.getCorporation().getCorpId());

        } catch (Exception ex) {
            log.error(ex.getMessage());
        }

        final UserAndCorp userAndCorp = new UserAndCorp(corpUser.getUserId(), corpUser.getCorporation().getCorpId(), corpUser.getCorporation().getCorpId());

        return callCommonService(getApplicationListURL, userAndCorp, ApplicationListRespDto.class, null).block();
    }

    @SneakyThrows
    private <T, R> Mono<R> callCommonService(String url, T requestBody, Class<R> responseType, String bearerToken) {
        log.info(COMMON_MARKER, "{} [callCommonService] [START] [URL: {}] [RequestBody: {}]", LOG_PREFIX, url, requestBody);

        HttpHeaders headers = utilityFunctions.getHeaders(requestBody, bearerToken);
        long startTime = System.currentTimeMillis();

        return apiClientCallService.sendPostRequest(url, requestBody, headers, responseType)
                .doOnSuccess(res -> log.info(COMMON_MARKER, "{} [callCommonService] [SUCCESS] [Response: {}]", LOG_PREFIX, res))
                .doOnTerminate(() -> log.info(COMMON_MARKER, "{} [callCommonService] [END] [Duration: {} ms]", LOG_PREFIX, (System.currentTimeMillis() - startTime)))
                .onErrorResume(e -> handleCommonFailure(e, requestBody, responseType));
    }
	
	private <R> Mono<R> handleCommonFailure(Throwable e, Object requestBody, Class<R> responseType) {
        if (e instanceof WebClientResponseException webClientEx) {
            log.error(COMMON_MARKER, "{} [handleCommonFailure] [WebClient ERROR] [Status={} Message={}] [RequestBody: {}]",
                    LOG_PREFIX, webClientEx.getStatusCode(), webClientEx.getMessage(), requestBody);

            if (webClientEx.getStatusCode().is5xxServerError()) {
                return Mono.just(getDefaultResponse(responseType));
            }
            return Mono.error(webClientEx);

        } else if (e instanceof DecodingException decodingEx) {  // This should now work for DecodingException
            log.error(COMMON_MARKER, "{} [handleCommonFailure] [DECODING ERROR] [Message={}] [RequestBody: {}]",
                    LOG_PREFIX, decodingEx.getMessage(), requestBody);
            return Mono.just(getDefaultResponse(responseType));

        } else if (e instanceof ConnectTimeoutException timeoutEx) {
            log.error(COMMON_MARKER, "{} [handleCommonFailure] [TIMEOUT ERROR] [Message={}] [RequestBody: {}]",
                    LOG_PREFIX, timeoutEx.getMessage(), requestBody);
            return Mono.just(getDefaultResponse(responseType));

        } else {
            log.error(COMMON_MARKER, "{} [handleCommonFailure] [UNKNOWN ERROR] [Type={}] [Message={}] [RequestBody: {}]",
                    LOG_PREFIX, e.getClass().getName(), e.getMessage(), requestBody);
            return Mono.error(e);
        }
    }

    private <R> R getDefaultResponse(Class<R> responseType) {
		    if (responseType != null) {
			      log.info(COMMON_MARKER, "{} [getDefaultResponse] [START] [responseType={}]", LOG_PREFIX, responseType.getSimpleName());

        if (responseType.equals(SecretQuestionApiResponse.class)) {
            return responseType.cast(SecretQuestionApiResponse.DEFAULT_INSTANCE);
        } else if (responseType.equals(SecretQuestionHeaderResp.class)) {
            return responseType.cast(SecretQuestionHeaderResp.DEFAULT_INSTANCE);
        } else if (responseType.equals(CommonValidateSecretQuestionRespDto.class)) {
            return responseType.cast(CommonValidateSecretQuestionRespDto.DEFAULT_INSTANCE);
        }
        return null;
        }
        return null;
	}
}
