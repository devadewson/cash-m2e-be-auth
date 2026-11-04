package com.m2e.authetication.dto.s2u.pushtac;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.m2e.authetication.dto.s2u.S2UBaseRespDto;
import lombok.Data;

@Data
@JsonTypeName("CHECK_MDIP")
public class S2UCheckMdipAvailabilityRespDto extends S2UBaseRespDto {

}
