package com.example.kira.authservice.data.dto;

import java.util.UUID;

public class RoleResponseDTO {

    private UUID roleId;
    private String roleName;
    private String roleDescription;

    // Constructors
    public RoleResponseDTO() {
    }

    public RoleResponseDTO(UUID roleId, String roleName, String roleDescription) {
        this.roleId = roleId;
        this.roleName = roleName;
        this.roleDescription = roleDescription;
    }

    // Getters and Setters
    public UUID getRoleId() {
        return roleId;
    }

    public void setRoleId(UUID roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleDescription() {
        return roleDescription;
    }

    public void setRoleDescription(String roleDescription) {
        this.roleDescription = roleDescription;
    }
}