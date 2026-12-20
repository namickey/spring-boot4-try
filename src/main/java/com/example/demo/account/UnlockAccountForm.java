package com.example.demo.account;

import jakarta.validation.constraints.NotNull;

public record UnlockAccountForm(
        @NotNull Integer versionNo) {
}
