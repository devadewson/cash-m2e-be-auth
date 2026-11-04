package com.m2e.authetication.service;

import com.m2e.authetication.consts.UserStatus;
import com.m2e.model.sso.base.Corp;
import com.m2e.model.sso.base.CorpStatusMaintenance;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CorpUserRoleServiceTest {

    @Test
    void test_active_company() {
        Corp corp = new Corp();
        CorpStatusMaintenance maintenance = new CorpStatusMaintenance();
        maintenance.setCode("active");
        corp.setCorpStatus(maintenance);
        boolean result = (corp.getCorpStatus() == null || !UserStatus.ACTIVE.getDescription().equalsIgnoreCase(corp.getCorpStatus().getCode()));
        
        Assertions.assertFalse(result);
    }

//    @Mock
//    CorpUserRoleRepository corpUserRoleRepository;
//    @Mock
//    CorpUserRepository corpUserRepository;
//    @Mock
//    SsoRoleMaintenanceRepository ssoRoleMaintenanceRepository;
//    @Mock
//    CorpUserRoleApplicationRepository corpUserRoleApplicationRepository;
//    @Mock
//    ApplicationMaintenanceRepository applicationMaintenanceRepository;
//
//    @InjectMocks
//    private CorpUserRoleService corpUserRoleService;
//
//    @BeforeEach
//    public void setUp() {
//        MockitoAnnotations.initMocks(this);
//    }
//
//    @Test
//    void getUserRoleDetail() {
//        // Given
//        String corpUserId = "02";
//
//        CorpUser corpUser = new CorpUser();
//        corpUser.setUserId(corpUserId);
//
//        CorpUserRole corpUserRole = new CorpUserRole();
//        SsoRoleMaintenance ssoRoleMaintenance = new SsoRoleMaintenance();
//
//        ssoRoleMaintenance.setCode("Maker");
//        corpUserRole.setSsoRole(ssoRoleMaintenance);
//        List<CorpUserRole> userRoles = new ArrayList<>();
//        userRoles.add(corpUserRole);
//
//        ApplicationMaintenance applicationMaintenance = new ApplicationMaintenance();
//        applicationMaintenance.setId("01");
//        applicationMaintenance.setDescription("Task List");
//
//        CorpUserRoleApplication corpUserRoleApplication = new CorpUserRoleApplication();
//        corpUserRoleApplication.setApplication(applicationMaintenance);
//
//        when(corpUserRepository.findByUserId("02")).thenReturn(Optional.of(corpUser));
//        when(corpUserRoleRepository.findByCorpUser(corpUser)).thenReturn(userRoles);
//        when(ssoRoleMaintenanceRepository.findByCodeAndIsDeleted(anyString(), eq(Status.UNDELETED.getCode()))).thenReturn(ssoRoleMaintenance);
//        when(corpUserRoleApplicationRepository.findByCorpUserRole(corpUserRole)).thenReturn(corpUserRoleApplication);
//        when(applicationMaintenanceRepository.findByIdAndIsDeleted("01", Status.UNDELETED.getCode())).thenReturn(applicationMaintenance);
//
//        // When
//        List<SsoRoleMaintenanceResDto> result = corpUserRoleService.getUserRoleDetail(corpUserId);
//
//        // Then
//        assertNotNull(result);
//        assertNotNull(result.get(0).getApplication());
//        assertNotNull(result.get(0).getCode());
//    }
//
//    @Test
//    void testRetrieveApplication_WhenCorpUserRoleApplicationExists_ThenReturnApplicationDescription() {
//
//        // Given
//        CorpUserRole corpUserRole = new CorpUserRole();
//        corpUserRole.setId("1");
//
//        ApplicationMaintenance applicationMaintenance = new ApplicationMaintenance();
//        applicationMaintenance.setId("01");
//        applicationMaintenance.setDescription("Task List");
//
//        CorpUserRoleApplication corpUserRoleApplication = new CorpUserRoleApplication();
//        corpUserRoleApplication.setApplication(applicationMaintenance);
//
//        when(corpUserRoleApplicationRepository.findByCorpUserRole(corpUserRole)).thenReturn(corpUserRoleApplication);
//        when(applicationMaintenanceRepository.findByIdAndIsDeleted("01", Status.UNDELETED.getCode())).thenReturn(applicationMaintenance);
//
//        // When
//        Optional<ApplicationMaintenance> result = corpUserRoleService.retrieveApplication(corpUserRole);
//
//        // Then
//        assertTrue(result.isPresent());
//        assertEquals("Task List", result.get().getDescription());
//    }
//
//    @Test
//    void testRetrieveApplication_WhenCorpUserRoleApplicationDoesNotExist_ThenReturnNull() {
//        // Given
//        CorpUserRole corpUserRole = new CorpUserRole();
//
//        when(corpUserRoleApplicationRepository.findByCorpUserRole(corpUserRole)).thenReturn(null);
//
//        // When
//        Optional<ApplicationMaintenance> result = corpUserRoleService.retrieveApplication(corpUserRole);
//
//        // Then
//        assertEquals(Optional.empty(), result);
//    }
//
//    @Test
//    void testGetUserMenuListForAdmin() {
//        // Given
//        String corpUserId = "02";
//        CorpUser corpUser = new CorpUser();
//        corpUser.setUserId(corpUserId);
//
//        SsoRoleMaintenance ssoRoleMaintenanceAdmin = new SsoRoleMaintenance();
//        ssoRoleMaintenanceAdmin.setCode("Admin");
//        SsoRoleMaintenance ssoRoleMaintenanceUser = new SsoRoleMaintenance();
//        ssoRoleMaintenanceUser.setCode("User");
//
//        // Mocking corpUserRoleRepository
//        List<CorpUserRole> userRoles = new ArrayList<>();
//        CorpUserRole corpUserRoleAdmin = new CorpUserRole();
//        CorpUserRole corpUserRoleUser = new CorpUserRole();
//        corpUserRoleAdmin.setCorpUser(corpUser);
//        corpUserRoleAdmin.setSsoRole(ssoRoleMaintenanceAdmin);
//        corpUserRoleUser.setCorpUser(corpUser);
//        corpUserRoleUser.setSsoRole(ssoRoleMaintenanceUser);
//
//        userRoles.add(corpUserRoleUser);
//        userRoles.add(corpUserRoleAdmin);
//
//        when(corpUserRepository.findByUserId(corpUserId)).thenReturn(Optional.of(corpUser));
//        when(corpUserRoleRepository.findByCorpUser(corpUser)).thenReturn(userRoles);
//        when(ssoRoleMaintenanceRepository.findByCodeAndIsDeleted(anyString(), eq(Status.UNDELETED.getCode())))
//                .thenReturn(ssoRoleMaintenanceAdmin, ssoRoleMaintenanceUser);
//
//        // When
//        List<String> menuList = corpUserRoleService.getUserMenuList(corpUserId);
//
//        // Then
//        assertEquals(7, menuList.size()); // Assuming that there are 7 menu items for admin and user combined
//        assertTrue(menuList.contains(MenuCode.USER_ADMINISTRATION.getValue()));
//        assertTrue(menuList.contains(MenuCode.HELP.getValue()));
//    }
}