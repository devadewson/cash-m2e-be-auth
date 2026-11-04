package com.m2e.authetication.dto.refreshtoken;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefreshTokenReqTest {

    @Test
    void getCurrCorpId_with_null_default_corp_id() {
        RefreshTokenReq r = new RefreshTokenReq();
        r.setCurrCorpId(null);

        Exception e = assertThrows(UnsupportedOperationException.class, () -> {
            String result = r.getCurrCorpId(null);
            assertNull(result);
        });

        assertTrue(e.getMessage().contains("The Default Value of Corp ID in Refresh Token payload cannot be Null"));
    }


    @Test
    void getCurrCorpId_with_emptied_default_corp_id() {
        RefreshTokenReq r = new RefreshTokenReq();
        r.setCurrCorpId(null);

        Exception e = assertThrows(UnsupportedOperationException.class, () -> {
            String result = r.getCurrCorpId("");
            assertNull(result);
        });

        assertTrue(e.getMessage().contains("The Default Value of Corp ID in Refresh Token payload cannot be Null"));
    }

    @Test
    void getCurrCorpId_with_valid_default_corp_id() {
        RefreshTokenReq r = new RefreshTokenReq();
        r.setCurrCorpId(null);
        assertEquals(r.getCurrCorpId("default_value"), "default_value");
    }

    @Test
    void getCurrCorpId_with_valid_default_corp_id_and_emptied_current_corp_id() {
        RefreshTokenReq r = new RefreshTokenReq();
        r.setCurrCorpId("");
        assertEquals(r.getCurrCorpId("default_value"), "default_value");
    }

    @Test
    void getCurrCorpId_with_valid_default_corp_id_and_valid_current_corp_id() {
        RefreshTokenReq r = new RefreshTokenReq();
        r.setCurrCorpId("valid_value");
        assertEquals(r.getCurrCorpId("default_value"), "valid_value");
    }


}