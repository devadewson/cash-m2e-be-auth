package com.m2e.authetication.dto.login;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Objects;

@Data
public class SsoRoleMaintenanceResDto {

    private String application;
    private String applicationURL;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SsoRoleMaintenanceResDto that = (SsoRoleMaintenanceResDto) o;
        return Objects.equals(application, that.application);
    }

    @Override
    public int hashCode() {
        return Objects.hash(application);
    }
}
