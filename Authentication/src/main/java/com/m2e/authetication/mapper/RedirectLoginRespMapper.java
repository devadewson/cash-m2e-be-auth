package com.m2e.authetication.mapper;

import com.m2e.authetication.dto.login.QueryUserProfileResponse;
import com.m2e.authetication.dto.login.RedirectLoginRespDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RedirectLoginRespMapper {

    @Mapping(target = "userId", source = "queryUserProfileResponse.userID")
    @Mapping(target = "userName", source = "queryUserProfileResponse.userName")
    @Mapping(target = "companyId", source = "queryUserProfileResponse.companyID")
    @Mapping(target = "countryCd", source = "queryUserProfileResponse.countryCode")
    @Mapping(target = "tokenId", source = "queryUserProfileResponse.tokenIndi")
    @Mapping(target = "accessToken", source = "jwt")
    @Mapping(target = "refreshToken", source = "refreshToken")
    @Mapping(target = "userStatus", source = "queryUserProfileResponse.userStatus")
    RedirectLoginRespDto mapToRedirectLoginRespDto(QueryUserProfileResponse queryUserProfileResponse, String jwt,
                                                   String refreshToken);

}
