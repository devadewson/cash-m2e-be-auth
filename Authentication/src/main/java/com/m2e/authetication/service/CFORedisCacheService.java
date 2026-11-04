package com.m2e.authetication.service;

import com.m2e.utils.redis.helper.RedisHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import static com.m2e.authetication.consts.AcctRedisKeyEnum.*;

@Service
@Slf4j
public class CFORedisCacheService {
    @Autowired
    private RedisHelper redisHelper;

    @Async
    public void removeOtherBankFromCache(String userId, String corpId) {
        redisHelper.deleteCachesWithPattern(BD_AM_OB_DP_ACCTLIST + "_" + userId + "_" + corpId + "*");
        redisHelper.deleteCachesWithPattern(BD_AM_OB_LN_ACCTLIST + "_" + userId + "_" + corpId + "*");
        log.info("remove other bank from cache for {} - {}", corpId, userId);
    }

    @Async
    public void removeOverviewFromCache(String userId, String corpId) {
        redisHelper.deleteCachesWithPattern(BD_AM_OV_STATS + "_" + userId + "_" + corpId + "_*");
        redisHelper.deleteCachesWithPattern(BD_AM_OV_GRAPH + "_" + userId + "_" + corpId + "_*");
        log.info("remove overview from cache for {} - {}", corpId, userId);
    }

}
