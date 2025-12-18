package com.project.ratio_app.requests;

import com.project.ratio_app.user.Role;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class UserRoleUpdateRequest {

    @NotNull(message = "Role must not be null")
    private Role role;

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}

