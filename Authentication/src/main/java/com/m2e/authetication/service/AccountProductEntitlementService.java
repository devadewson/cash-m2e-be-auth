package com.m2e.authetication.service;

import static com.m2e.authetication.consts.AcctProductEntitlementConst.*;

import com.m2e.authetication.common.ExternalClient;
import com.m2e.authetication.consts.ApplicationCode;
import com.m2e.authetication.dto.common.ApiResponse;
import com.m2e.authetication.dto.integration.cashlite.acctproduct.request.CamelCaseCashliteProductReq;
import com.m2e.authetication.dto.integration.cashlite.acctproduct.request.SnakeCaseCashliteProductAcctReq;
import com.m2e.authetication.dto.integration.cashlite.acctproduct.response.CashliteProductAcctDataRes;
import com.m2e.authetication.dto.integration.cashlite.acctproduct.response.CashliteProductAcctDto;
import com.m2e.utils.jwtutils.dto.UserAndCorp;
import com.m2e.utils.redis.helper.RedisHelper;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
public class AccountProductEntitlementService {
    private final ExternalClient externalClient;
    private final RedisHelper redisHelper;

    @Value("${m2e.integration.cashlite.enabled:false}")
    private boolean cashliteEnabled;

    @Async
    public void saveEntitlementToCache(UserAndCorp userAndCorp) {
        if (!cashliteEnabled) {
            log.info(
                    "Cashlite entitlement is disabled (m2e.integration.cashlite.enabled=false). Skipping cache update.");
            return;
        }
        saveProductEntitlementToCache(userAndCorp);
        saveAcctProductEntitlementToCache(userAndCorp);
    }

    private void saveProductEntitlementToCache(UserAndCorp userAndCorp) {
        log.trace("start saveProductEntitlementToCache()");
        List<CashliteProductAcctDto> productList =
                getProductFromThirdParty(userAndCorp.getUserIdFromSwapCompany(), userAndCorp.getCorpId());
        productList.forEach(product -> {
            if (!PRODUCT_CODES_TO_CACHE.contains(product.getProductName())) return;
            String redisKey =
                    redisHelper.buildCacheKey(userAndCorp, USER_PRODUCT_LIST_REDIS_KEY, product.getProductName());
            redisHelper.save(redisKey, true);
            log.info("added product entitlement to cache for {}", redisKey);
        });
        log.trace("end saveProductEntitlementToCache()");
    }

    private void saveAcctProductEntitlementToCache(UserAndCorp userAndCorp) {
        log.trace("start saveAcctProductEntitlementToCache()");
        List<CashliteProductAcctDto> productAcctList =
                getProductAcctFromThirdParty(userAndCorp.getUserIdFromSwapCompany(), userAndCorp.getCorpId());
        productAcctList.forEach(product -> {
            if (!PRODUCT_CODES_TO_CACHE.contains(product.getProductName())) return;
            product.getAcctList().forEach(acct -> {
                String redisKey = redisHelper.buildCacheKey(
                        userAndCorp,
                        USER_ACCT_PRODUCT_LIST_REDIS_KEY,
                        product.getProductName(),
                        acct.getAcctno(),
                        acct.getCurrencyCode());
                redisHelper.save(redisKey, true);
                log.info("added account product entitlement to cache for {}", redisKey);
            });
        });
        log.trace("end saveAcctProductEntitlementToCache()");
    }

    private List<CashliteProductAcctDto> getProductFromThirdParty(String userId, String corpId) {
        ApiResponse<CashliteProductAcctDataRes> response = externalClient.getProductEntitlement(
                new CamelCaseCashliteProductReq(ApplicationCode.CASHLITE.getCode(), userId, corpId));
        if ("0".equals(response.getMsgHeader().getResponseCode())) {
            CashliteProductAcctDataRes responseBody = response.getMsgBody();
            if (responseBody == null || responseBody.getProductList() == null) return new ArrayList<>();
            else return responseBody.getProductList();
        }
        log.error(
                "Failed Cashlite call with error code {}",
                response.getMsgHeader().getResponseCode());
        return new ArrayList<>();
    }

    private List<CashliteProductAcctDto> getProductAcctFromThirdParty(String userId, String corpId) {
        ApiResponse<CashliteProductAcctDataRes> productAcctRes = externalClient.getAcctProductEntitlement(
                new SnakeCaseCashliteProductAcctReq(ApplicationCode.CASHLITE.getCode(), userId, corpId));
        if ("0".equals(productAcctRes.getMsgHeader().getResponseCode())) {
            CashliteProductAcctDataRes productAcctApiResBody = productAcctRes.getMsgBody();
            if (productAcctApiResBody == null || productAcctApiResBody.getProductList() == null)
                return new ArrayList<>();
            else return productAcctApiResBody.getProductList();
        }
        log.error(
                "Failed Cashlite call with error code {}",
                productAcctRes.getMsgHeader().getResponseCode());
        return new ArrayList<>();
    }
}
