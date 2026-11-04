package com.m2e.authetication.common;

import static com.m2e.authetication.consts.HostSystem.CASHLITE;
import static com.m2e.authetication.consts.PropertyUrlConstant.CASHLITE_PRODUCT_ACCT_URL_PROPERTY;
import static com.m2e.authetication.consts.PropertyUrlConstant.CASHLITE_PRODUCT_URL_PROPERTY;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.m2e.authetication.config.IntegrationProperties;
import com.m2e.authetication.dto.common.ApiResponse;
import com.m2e.authetication.dto.common.ErrorResponse;
import com.m2e.authetication.dto.integration.HostErrorCategory;
import com.m2e.authetication.dto.integration.cashlite.acctproduct.request.CamelCaseCashliteProductReq;
import com.m2e.authetication.dto.integration.cashlite.acctproduct.request.SnakeCaseCashliteProductAcctReq;
import com.m2e.authetication.dto.integration.cashlite.acctproduct.response.CashliteProductAcctDataRes;
import com.m2e.authetication.dto.integration.cashlite.acctproduct.response.CashliteProductAcctRes;
import com.m2e.authetication.repository.ErrorCodeRepository;
import com.m2e.utils.webclient.dto.ApiRequestDTO;
import com.m2e.utils.webclient.dto.ApiResponseWrapperDTO;
import com.m2e.utils.webclient.service.APIClientService;
import java.util.LinkedHashMap;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
public class ExternalClient {
    private final IntegrationProperties integrationProperties;
    private final APIClientService apiClientService;
    private final ErrorCodeRepository errorCodeRepository;
    private final ObjectMapper objectMapper;

    @SneakyThrows(JsonProcessingException.class)
    public ApiResponse<CashliteProductAcctDataRes> getProductEntitlement(
            CamelCaseCashliteProductReq cashliteProductAcctReq) {
        ApiRequestDTO<CashliteProductAcctRes> requestDTO =
                setApiRequestDTO(cashliteProductAcctReq, CASHLITE_PRODUCT_URL_PROPERTY);
        log.info(
                "Calling {}{} with body {}",
                requestDTO.getBaseUrl(),
                requestDTO.getUri(),
                objectMapper.writeValueAsString(requestDTO.getBody()));

        ApiResponseWrapperDTO apiResponseWrapper = apiClientService.callHost(
                requestDTO,
                responseCode -> errorCodeRepository.findByErrorCategoryAndHostSystemAndSystemCode(
                        HostErrorCategory.QACSLST.name(), CASHLITE, responseCode));

        CashliteProductAcctRes resp = setApiResponse(apiResponseWrapper, CashliteProductAcctRes.class);
        CashliteProductAcctDataRes respData;
        if (resp != null) {
            if (!"0".equals(resp.getStatusCode())) {
                log.error("Error code for {} third party call: {}", requestDTO.getUri(), resp.getStatusCode());
                return new ApiResponse<>(new ErrorResponse("500"), null);
            }
            respData = resp.getData();
            return new ApiResponse<>(new ErrorResponse(resp.getStatusCode()), respData);
        }
        return new ApiResponse<>(new ErrorResponse(apiResponseWrapper.getCode()), null);
    }

    @SneakyThrows(JsonProcessingException.class)
    public ApiResponse<CashliteProductAcctDataRes> getAcctProductEntitlement(
            SnakeCaseCashliteProductAcctReq cashliteProductAcctReq) {
        ApiRequestDTO<CashliteProductAcctRes> requestDTO =
                setApiRequestDTO(cashliteProductAcctReq, CASHLITE_PRODUCT_ACCT_URL_PROPERTY);
        log.info(
                "Calling {}{} with body {}",
                requestDTO.getBaseUrl(),
                requestDTO.getUri(),
                objectMapper.writeValueAsString(requestDTO.getBody()));

        ApiResponseWrapperDTO apiResponseWrapper = apiClientService.callHost(
                requestDTO,
                responseCode -> errorCodeRepository.findByErrorCategoryAndHostSystemAndSystemCode(
                        HostErrorCategory.QACSLST.name(), CASHLITE, responseCode));

        CashliteProductAcctRes resp = setApiResponse(apiResponseWrapper, CashliteProductAcctRes.class);
        CashliteProductAcctDataRes respData;
        if (resp != null) {
            if (!"0".equals(resp.getStatusCode())) {
                log.error("Error code for {} third party call: {}", requestDTO.getUri(), resp.getStatusCode());
                return new ApiResponse<>(new ErrorResponse("500"), null);
            }
            respData = resp.getData();
            return new ApiResponse<>(new ErrorResponse(resp.getStatusCode()), respData);
        }
        return new ApiResponse<>(new ErrorResponse(apiResponseWrapper.getCode()), null);
    }

    private <A, T> ApiRequestDTO<T> setApiRequestDTO(A requestBody, String urlPropertyKey) {
        ApiRequestDTO<T> requestDTO = new ApiRequestDTO<>();
        requestDTO.setBaseUrl(integrationProperties.getRestUrl(urlPropertyKey).getUrl());
        requestDTO.setUri(integrationProperties.getRestUrl(urlPropertyKey).getUri());
        requestDTO.setBody(requestBody);
        requestDTO.setHttpMethod(HttpMethod.POST);
        requestDTO.setResponseCodePattern("$.status_code");
        requestDTO.setResponseType(new ParameterizedTypeReference<T>() {});

        return requestDTO;
    }

    private <T> T setApiResponse(ApiResponseWrapperDTO apiResponseWrapper, Class<T> responseType) {
        log.info("api returned by host --> {}", apiResponseWrapper);
        Object responseData = apiResponseWrapper.getData();

        if (responseData != null) {
            try {
                if (responseData instanceof LinkedHashMap<?, ?>) {
                    return objectMapper.convertValue(responseData, responseType);
                } else {
                    return responseType.cast(responseData);
                }
            } catch (ClassCastException e) {
                log.error(
                        "Type mismatch: expected {}, but got {}",
                        responseType.getName(),
                        responseData.getClass().getName());
                return null;
            } catch (IllegalArgumentException e) {
                log.error("Failed to convert LinkedHashMap to {}", responseType.getName(), e);
                return null;
            }
        }
        return null;
    }
}
