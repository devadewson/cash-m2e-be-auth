package com.m2e.authetication.dto.login.ssotoken;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GenerateSsoTokenResDto {
    private Header header;
    private GenerateSsoTokenResBodyDto body;
}
