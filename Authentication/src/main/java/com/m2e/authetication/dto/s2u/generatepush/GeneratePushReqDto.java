package com.m2e.authetication.dto.s2u.generatepush;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;

@Data
@AllArgsConstructor
public class GeneratePushReqDto {
    private String country;
    private ArrayList<String> taskList;
}
