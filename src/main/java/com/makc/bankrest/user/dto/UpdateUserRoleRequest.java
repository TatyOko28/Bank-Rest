package com.makc.bankrest.user.dto;

import com.makc.bankrest.common.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRoleRequest {

    @NotNull(message = "Role must not be null")
    private Role role;
}