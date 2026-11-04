package com.m2e.authetication.dto.s2u;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.m2e.authetication.consts.S2UResponseType;
import com.m2e.authetication.dto.s2u.generatepush.GeneratePushRespDto;
import com.m2e.authetication.dto.s2u.pushtac.S2UCheckMdipAvailabilityRespDto;
import lombok.Data;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type",
        defaultImpl = S2UBaseRespDto.class,
        visible = false
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = GeneratePushRespDto.class, name = "GENERATE_PUSH"),
        @JsonSubTypes.Type(value = S2UCheckMdipAvailabilityRespDto.class, name = "CHECK_MDIP")
})
@Data
public class S2UBaseRespDto {
    @JsonIgnore
    private S2UResponseType type;  // type discriminator

    private boolean mdipAvailability;
    public static final S2UBaseRespDto DEFAULT_INSTANCE = new S2UBaseRespDto();
}
