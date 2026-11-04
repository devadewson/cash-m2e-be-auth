package com.m2e.authetication.mapper;

import com.m2e.model.sso.audit.SystemProvider;
import com.m2e.model.sso.base.CfoLoginHistory;
import com.m2e.model.sso.base.Corp;
import com.m2e.model.sso.base.CorpUser;
import com.m2e.model.sso.base.ErrorMaintenance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CfoLoginHistoryMapper {

    @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID().toString())")
    @Mapping(target = "sessionId", source = "newAccessToken")
    @Mapping(target = "loginTime", expression = "java(java.time.OffsetDateTime.now())")
    @Mapping(target = "corporation", source = "corporation")
    @Mapping(target = "createdDate", expression = "java(java.time.OffsetDateTime.now())")
    @Mapping(target = "createdTimeStamp", expression = "java(java.time.Instant.now())")
    @Mapping(target = "error", source = "switchCompany")
    @Mapping(target = "systemProvider", source = "existingEntity.systemProvider")
    @Mapping(target = "createdBy", source = "existingEntity.createdBy")
    @Mapping(target = "logoffTime", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    CfoLoginHistory mapToCfoLoginHistory(CfoLoginHistory existingEntity, String newAccessToken,
                                         Corp corporation, ErrorMaintenance switchCompany);
    
    @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID().toString())")
    @Mapping(target = "loginTime", expression = "java(java.time.OffsetDateTime.now())")
    @Mapping(target = "createdDate", expression = "java(java.time.OffsetDateTime.now())")
    @Mapping(target = "createdTimeStamp", expression = "java(java.time.Instant.now())")
    @Mapping(target = "userId", expression = "java(corpUser != null ? corpUser.getUserId() : userId)")
    @Mapping(target = "corporation", expression = "java(corpUser != null ? corpUser.getCorporation() : null)")
    @Mapping(target = "systemProvider", expression = "java(corpUser != null ? corpUser.getSystemProvider() : systemProvider)")
    @Mapping(target = "error", source = "errorMaintenance")
    @Mapping(target = "sessionId", source = "token")
    @Mapping(target = "refreshToken", source = "refreshToken")
    @Mapping(target = "createdBy", source = "userId")
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "remoteIp", expression = "java(remoteIp != null ? remoteIp : null )")
    CfoLoginHistory mapToNewCfoLoginHistory(ErrorMaintenance errorMaintenance, CorpUser corpUser, String userId,
                                                     SystemProvider systemProvider, String token, String refreshToken, String remoteIp);

}
