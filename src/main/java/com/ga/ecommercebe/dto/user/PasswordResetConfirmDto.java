package com.ga.ecommercebe.dto.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PasswordResetConfirmDto {
    private String token;
    private String newPassword;
}
