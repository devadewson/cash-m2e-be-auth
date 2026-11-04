package com.m2e.authetication.dto.login;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.m2e.authetication.dto.s2u.S2UBaseRespDto;
import lombok.*;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponseDto implements Serializable {

    public static final String NAY = "N";

    private String userStatus;
    private String userId;
    private String userName;
    private String companyId;
    private String companyName;
    private String applicationId;
    private String countryCd;
    private String lastLogin;
    private String registeredDate;
    private Boolean coolingPeriod;
    private String tokenId;
    private String accessToken;
    private String refreshToken;
    private String email;
    private Boolean secretQuestionFlag;
    private String idNumber;
    private String idType;
    private String mobileNumber;
    private String isHomePageExplored;
    private String isAdminPageExplored;
    private Boolean firstTimeLogin;
    private String timeZone;

    private String isBDOverviewExplored;
    private String isBDDepositExplored;
    private String isBDLoanExplored;
    private String isBDStatementExplored;
    private String isBDAutoFinanceExplored;

    private String isBDInvestmentExplored;
    private String isBDCorporateCardExplored;
    private String isBDTradeExplored;
    private String isBDOtherBankExplored;

    private String idleTimeout;
    private String idleTimeoutGracePeriod;
    private String sessionTimeout;
    private String sessionTimeoutGracePeriod;
    private String jwtTokenTimeout;

    // RSA
    private String deviceTokenCookie;
    private String rsaTransactionId;

    //S2U response
    private S2UBaseRespDto s2u;

    public static final LoginResponseDto DEFAULT_INSTANCE = new LoginResponseDto();
}
