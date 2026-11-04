package com.m2e.authetication.dto.login.ssotoken;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RedirectDetailsReqDto {
    private String company_id;
    private String user_id;
    @JsonProperty("token_Indi")
    private String token_Indi;
    private String application_id;
    private String target_page;
    private String acc_no;
    private String acc_type;
    private String curr;

}
