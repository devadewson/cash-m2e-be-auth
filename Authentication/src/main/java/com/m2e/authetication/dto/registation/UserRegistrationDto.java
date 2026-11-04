package com.m2e.authetication.dto.registation;

import lombok.Data;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import java.util.Date;
import java.util.UUID;

@Data
public class UserRegistrationDto {
    private UUID id;
    private String userId;
    private String secretQuestionOne;
    private String secretAnswerOne;
    private String secretQuestionTwo;
    private String secretAnswerTwo;
    private String secretQuestionThree;
    private String secretAnswerThree;
    private String pin;
    private String country;
    private String corpId;
    private String mobileNo;
    private String registrationStatus;
    private String deviceId;
    private String s2uDeviceId;
    private String deviceName;
    private Date registerDate;
    private Date insertDt;
    private Date updateDt;
    private boolean biometricEnabled;
    private String biometricKey;
    private int tokenIndi;
    private String deviceType;
    private String deviceVersion;
    private String profileKey;
    private String hotp;
    private String totp;
    private String preferLang;
    private String displayName;
    private String s2uFePubKey;
    private String s2uFeSecretKey;
    private int pinCount;
    private int qnaCount;
    private String tncAcceptance;
    private String image;
    private String imageName;
    private Date tncAcceptanceDt;
    private String coolingPeriod;
    private String coolingHours;
    private String serialNumber;
}
