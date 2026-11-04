package com.m2e.authetication.dto.s2u.generatepush;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.m2e.authetication.dto.s2u.S2UBaseRespDto;
import lombok.Data;

@Data
@JsonTypeName("GENERATE_PUSH")
public class GeneratePushRespDto extends S2UBaseRespDto {
    private String id;
    private String push;

    public static final GeneratePushRespDto DEFAULT_INSTANCE = new GeneratePushRespDto();
}
