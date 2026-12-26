package com.example.demo.account.mfa;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EditMfaForm(boolean enabled, @NotBlank String password, @NotNull Integer versionNo) {

    @Override
    public String toString() {
        return "EditMfaForm[enabled=" + enabled + ", versionNo=" + versionNo + "]";
    }
}
