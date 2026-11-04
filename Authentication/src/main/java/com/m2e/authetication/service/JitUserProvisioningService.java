package com.m2e.authetication.service;

import com.m2e.authetication.consts.RCASLoginProvider;
import com.m2e.authetication.dto.login.QueryUserProfileResponse;
import com.m2e.authetication.repository.*;
import com.m2e.model.sso.audit.SystemProvider;
import com.m2e.model.sso.base.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Just-In-Time (JIT) User Provisioning Service.
 *
 * Automatically creates the required SSO database records (Corp, CorpUser,
 * CorpUserRole,
 * CorpApp, CorpUserRoleApp) when a user that is valid in RCAS attempts to login
 * but does
 * not yet exist in the local SSO database.
 *
 * This eliminates the need for manual SQL INSERT scripts for every new user.
 */
@Service
@Slf4j
public class JitUserProvisioningService {

    private static final String COUNTRY_CODE = "ID";
    private static final String CREATED_BY = "SYSTEM";
    private static final List<String> DEFAULT_ROLE_CODES = List.of("USER", "MAKER");
    private static final List<String> DEFAULT_APP_CODES = List.of("200", "201", "202", "203");

    @Autowired
    private CorpRepository corpRepository;

    @Autowired
    private CorpUserRepository corpUserRepository;

    @Autowired
    private CorpUserRoleRepository corpUserRoleRepository;

    @Autowired
    private SsoRoleMaintenanceRepository ssoRoleMaintenanceRepository;

    @Autowired
    private CorpStatusMaintenanceRepository corpStatusMaintenanceRepository;

    @Autowired
    private CountryMaintenanceRepository countryMaintenanceRepository;

    @Autowired
    private SystemProviderRepository systemProviderRepository;

    @Autowired
    private ApplicationMaintenanceRepository applicationMaintenanceRepository;

    @Autowired
    private CorpApplicationRepository corpApplicationRepository;

    @Autowired
    private CorpUserRoleApplicationRepository corpUserRoleApplicationRepository;

    @Autowired
    private ProviderMaintenanceRepository providerMaintenanceRepository;

    @Autowired
    private RcmsUserRepository rcmsUserRepository;

    /**
     * Provisions a new user in the local SSO database based on RCAS profile data.
     *
     * @param userProfile the user profile response from RCAS
     * @param corpId      the company/corp ID from the login request
     * @return the newly created and persisted CorpUser
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CorpUser provisionUser(QueryUserProfileResponse userProfile, String corpId) {
        log.info("JIT Provisioning started for userId: {}, corpId: {}", userProfile.getUserID(), corpId);

        String providerCode = RCASLoginProvider.fromName(userProfile.getProvider()).getProvider();

        // Defensive check: Ensure critical master data exists before proceeding
        if (systemProviderRepository.findByCode(providerCode) == null) {
            log.warn("JIT Provisioning aborted: SystemProvider '{}' not found in DB.", providerCode);
            return null;
        }
        if (corpStatusMaintenanceRepository.findByCodeIgnoreCase("ACTIVE").isEmpty()) {
            log.warn("JIT Provisioning aborted: CorpStatus 'ACTIVE' not found in DB.");
            return null;
        }

        // 1. Find or create Corporation
        Corp corp = findOrCreateCorp(corpId, providerCode, userProfile.getUserID());

        // 2. Create CorpUser
        CorpUser corpUser = createCorpUser(userProfile, corp, providerCode);

        // 3. Assign default roles (USER, MAKER)
        List<CorpUserRole> roles = assignDefaultRoles(corpUser);

        // 4. Map Corp to applications (200, 201, 202, 203) if not already mapped
        mapCorpToApplications(corp, providerCode);

        // 5. Map User Roles to applications
        mapUserRolesToApplications(roles);

        log.info("JIT Provisioning completed successfully for userId: {}", userProfile.getUserID());
        return corpUser;
    }

    /**
     * Finds an existing Corp by corpId or creates a new one.
     */
    private Corp findOrCreateCorp(String corpId, String providerCode, String userId) {
        String cifNo = null;
        try {
            cifNo = rcmsUserRepository.findCifNo(userId, corpId).orElse(null);
            log.info("Fetched CIF NO from DTB for userId: {}, corpId: {} -> cifNo: {}", userId, corpId, cifNo);
        } catch (Exception e) {
            log.warn("Failed to fetch CIF NO from DTB for userId: {}, corpId: {}. Error: {}", userId, corpId, e.getMessage());
        }

        Corp existingCorp = corpRepository.findByCorpId(corpId);
        if (existingCorp != null) {
            log.info("Corp already exists for corpId: {}", corpId);
            // If existing corp does not have CIF NO yet, populate it
            if ((existingCorp.getCifNo() == null || existingCorp.getCifNo().trim().isEmpty()) && cifNo != null) {
                log.info("Updating existing corp {} with cifNo: {}", corpId, cifNo);
                existingCorp.setCifNo(cifNo);
                existingCorp = corpRepository.save(existingCorp);
            }
            return existingCorp;
        }

        log.info("Corp not found for corpId: {}. Creating new Corp...", corpId);

        CorpStatusMaintenance activeStatus = corpStatusMaintenanceRepository.findByCodeIgnoreCase("ACTIVE")
                .orElse(null);
        SystemProvider systemProvider = systemProviderRepository.findByCode(providerCode);
        ProviderMaintenance provider = providerMaintenanceRepository.findByCodeIgnoreCase(providerCode).orElse(null);

        Corp corp = new Corp();
        corp.setId(UUID.randomUUID().toString());
        corp.setCorpId(corpId);
        corp.setCorpShortName(corpId);
        corp.setCorpLongName(corpId);
        corp.setCifNo(cifNo);
        corp.setCorpStatus(activeStatus);
        corp.setSystemProvider(systemProvider);
        corp.setProvider(provider);
        corp.setIsDeactivated(false);
        corp.setIsDeleted(false);
        corp.setIsSystem(false);
        corp.setCreatedBy(CREATED_BY);
        corp.setCreatedDate(OffsetDateTime.now());
        corp.setCreatedTimeStamp(Instant.now());
        corp.setVersion((short) 0);

        corp = corpRepository.save(corp);
        log.info("New Corp created with id: {} for corpId: {}, cifNo: {}", corp.getId(), corpId, cifNo);
        return corp;
    }

    /**
     * Creates a new CorpUser from the RCAS user profile data.
     */
    private CorpUser createCorpUser(QueryUserProfileResponse userProfile, Corp corp, String providerCode) {
        SystemProvider systemProvider = systemProviderRepository.findByCode(providerCode);
        CountryMaintenance country = countryMaintenanceRepository.findByCode(
                userProfile.getCountryCode() != null ? userProfile.getCountryCode() : COUNTRY_CODE).orElse(null);

        CorpUser corpUser = new CorpUser();
        corpUser.setUserId(userProfile.getUserID());
        corpUser.setUserName(userProfile.getUserName() != null ? userProfile.getUserName() : userProfile.getUserID());
        corpUser.setCorporation(corp);
        corpUser.setEmail(
                userProfile.getEmail() != null ? userProfile.getEmail() : userProfile.getUserID() + "@placeholder.net");
        corpUser.setMobileNumber(userProfile.getMobileNo() != null ? userProfile.getMobileNo() : "+628000000000");
        corpUser.setSystemProvider(systemProvider);
        corpUser.setCountry(country);
        corpUser.setIsUserExplored("N");
        corpUser.setIsDeactivated(false);
        corpUser.setIsDeleted(false);
        corpUser.setIsSystem(false);
        corpUser.setCreatedBy(CREATED_BY);
        corpUser.setCreatedDate(OffsetDateTime.now());
        corpUser.setCreatedTimeStamp(Instant.now());
        corpUser.setVersion((short) 0);

        corpUser = corpUserRepository.save(corpUser);
        log.info("CorpUser created for userId: {}", corpUser.getUserId());
        return corpUser;
    }

    /**
     * Assigns default SSO roles (USER, MAKER) to the newly created CorpUser.
     */
    private List<CorpUserRole> assignDefaultRoles(CorpUser corpUser) {
        SystemProvider systemProvider = corpUser.getSystemProvider();
        List<SsoRoleMaintenance> roles = ssoRoleMaintenanceRepository.findByCodeIn(DEFAULT_ROLE_CODES);

        if (roles.isEmpty()) {
            log.warn("No SSO roles found for codes: {}. Skipping role assignment.", DEFAULT_ROLE_CODES);
            return List.of();
        }

        List<CorpUserRole> savedRoles = roles.stream().map(role -> {
            CorpUserRole corpUserRole = new CorpUserRole();
            corpUserRole.setId(UUID.randomUUID().toString());
            corpUserRole.setCorpUser(corpUser);
            corpUserRole.setSsoRole(role);
            corpUserRole.setSystemProvider(systemProvider);
            corpUserRole.setCreatedBy(CREATED_BY);
            corpUserRole.setCreatedDate(OffsetDateTime.now());
            corpUserRole.setCreatedTimeStamp(Instant.now());
            corpUserRole.setVersion((short) 0);
            return corpUserRoleRepository.save(corpUserRole);
        }).toList();

        log.info("Assigned {} roles to userId: {}", savedRoles.size(), corpUser.getUserId());
        return savedRoles;
    }

    /**
     * Maps the Corporation to default applications (200, 201, 202, 203) if not
     * already mapped.
     */
    private void mapCorpToApplications(Corp corp, String providerCode) {
        SystemProvider systemProvider = systemProviderRepository.findByCode(providerCode);
        List<ApplicationMaintenance> apps = applicationMaintenanceRepository
                .findByCodeIn(DEFAULT_APP_CODES).orElse(List.of());

        int mapped = 0;
        for (ApplicationMaintenance app : apps) {
            if (!corpApplicationRepository.existsByCorporationAndApplication(corp, app)) {
                CorpApplication corpApp = new CorpApplication();
                corpApp.setId(UUID.randomUUID().toString());
                corpApp.setCorporation(corp);
                corpApp.setApplication(app);
                corpApp.setIsAppChecked(true);
                corpApp.setSystemProvider(systemProvider);
                corpApp.setCreatedBy(CREATED_BY);
                corpApp.setCreatedDate(OffsetDateTime.now());
                corpApp.setCreatedTimeStamp(Instant.now());
                corpApp.setVersion((short) 0);
                corpApplicationRepository.save(corpApp);
                mapped++;
            }
        }
        log.info("Mapped {} new applications to corp: {}", mapped, corp.getCorpId());
    }

    /**
     * Maps user roles to default applications so the user can access Quick Access
     * Options.
     */
    private void mapUserRolesToApplications(List<CorpUserRole> userRoles) {
        List<ApplicationMaintenance> apps = applicationMaintenanceRepository
                .findByCodeIn(DEFAULT_APP_CODES).orElse(List.of());

        int mapped = 0;
        for (CorpUserRole role : userRoles) {
            for (ApplicationMaintenance app : apps) {
                if (!corpUserRoleApplicationRepository.existsByCorpUserRoleAndApplication(role, app)) {
                    CorpUserRoleApplication roleApp = new CorpUserRoleApplication();
                    roleApp.setId(UUID.randomUUID().toString());
                    roleApp.setCorpUserRole(role);
                    roleApp.setCorpUser(role.getCorpUser());
                    roleApp.setApplication(app);
                    roleApp.setIsAppChecked("Y");
                    // get system provider from the first corp user role -> corp user -> system
                    // provider
                    roleApp.setSystemProvider(role.getCorpUser().getSystemProvider());
                    roleApp.setCreatedBy(CREATED_BY);
                    roleApp.setCreatedDate(OffsetDateTime.now());
                    roleApp.setCreatedTimeStamp(Instant.now());
                    roleApp.setVersion((short) 0);
                    corpUserRoleApplicationRepository.save(roleApp);
                    mapped++;
                }
            }
        }
        log.info("Mapped {} new role-application entries", mapped);
    }
}
