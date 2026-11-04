package com.m2e.authetication.service;

import com.m2e.authetication.common.Result;
import com.m2e.authetication.consts.BizErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Code200ProcessorTest {

    /**
     * To test when Password is required to change which is RCAS code of 200, then whether this is related to Temporary password or the password is expired
     * and thus forcing Corp User to quickly to renew the password after 90 days since last activity of changing password
     *
     * 200 denotes Password is required to change, however we do not know the reason why it is required to be changed till we check password aging.
     * To determine whether due to temporary password or password age is over 90 days.
     */
    @Test
    void required_change_password_and_password_is_expired_to_zero_day() {
        //Given
        String rcasCode = "200";
        String passwordValidity = "0";

        //When
        Result<String, Exception> result = Code200Processor.of(rcasCode, passwordValidity);

        //Then
        assertEquals(result.getData(), BizErrorCode.CFOAUTH1025.getValue());
    }

    @Test
    void required_change_password_and_password_is_expired_to_negative() {

        //Given
        String rcasCode = "200";
        String passwordValidity = "-1";

        //When
        Result<String, Exception> result = Code200Processor.of(rcasCode, passwordValidity);

        //Then
        assertEquals(result.getData(), BizErrorCode.CFOAUTH1025.getValue());
    }

    @Test
    void required_change_password_and_password_is_expired_to_one_day() {

        //Given
        String rcasCode = "200";
        String passwordValidity = "1";

        //When
        Result<String, Exception> result = Code200Processor.of(rcasCode, passwordValidity);

        //Then
        assertEquals(result.getData(), BizErrorCode.CFOAUTH1042.getValue());
    }

    @Test
    void not_required_change_password_and_password_is_expired_to_one_day() {

        //Given
        String rcasCode = "53"; //53 denotes Invalid Pin Character length which is a counterpart of 200
        String passwordValidity = "1";

        //When
        Result<String, Exception> result = Code200Processor.of(rcasCode, passwordValidity);

        //Then
        assertEquals(result.getData(), rcasCode);
    }

    @Test
    void not_required_change_password_and_password_is_expired_to_negative_one_day() {

        //Given
        String rcasCode = "53"; //53 denotes Invalid Pin Character length which is a counterpart of 200
        String passwordValidity = "-1";

        //When
        Result<String, Exception> result = Code200Processor.of(rcasCode, passwordValidity);

        //Then
        assertEquals(result.getData(), rcasCode);
    }

    @Test
    void not_required_change_password_and_password_is_expired_is_null() {

        //Given
        String rcasCode = "200"; //53 denotes Invalid Pin Character length which is a counterpart of 200
        String passwordValidity = null;

        //When
        Result<String, Exception> result = Code200Processor.of(rcasCode, passwordValidity);
        System.out.println(result.getData());
        //Then
        assertEquals(result.getData(), "Cannot parse null string");
    }



    @Test
    void getDefaultResult() {
        //When calling multiple times with different codes
        Result<String, Exception> result1 = Code200Processor.getDefaultResult("0");
        Result<String, Exception> result2 = Code200Processor.getDefaultResult("200");
        Result<String, Exception> result3 = Code200Processor.getDefaultResult("53");

        assertEquals("0", result1.getData());
        assertEquals("200", result2.getData());
        assertEquals("53", result3.getData());
    }
}