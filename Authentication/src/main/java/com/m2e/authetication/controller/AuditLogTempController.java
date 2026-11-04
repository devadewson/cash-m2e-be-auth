package com.m2e.authetication.controller;

import com.m2e.authetication.dto.common.ApiResponse;
import com.m2e.authetication.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Audit Log REST APIs for M2E",
        description = "Audit Log REST APIs in M2E Session Timeout, Registration not complete...."
)
@RestController
@RequestMapping("/v1/log")
@Slf4j
public class AuditLogTempController {

    @Autowired
    AuditLogService auditLogService;

    @Operation(
            summary = "Audit log for Session Timeout",
            description = "Audit log for Session Timeout")
    @PostMapping("/session-timeout")
    public ResponseEntity<ApiResponse<?>> logSessionTimeOut(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(auditLogService.logSessionTimeOut(auth, httpServletRequest));
    }

    @Operation(
            summary = "Audit log for Registration Not Complete",
            description = "Audit log for Registration Not Complete")
    @PostMapping("/registration-incomplete")
    public ResponseEntity<ApiResponse<?>> logRegistrationNotComplete(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth, HttpServletRequest httpServletRequest) {
        return ResponseEntity.status(HttpStatus.OK).body(auditLogService.logRegistrationNotComplete(auth, httpServletRequest));
    }
}
