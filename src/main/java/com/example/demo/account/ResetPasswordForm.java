package com.example.demo.account;

import jakarta.validation.constraints.NotNull;

public record ResetPasswordForm(
        @NotNull Integer versionNo) {
}
