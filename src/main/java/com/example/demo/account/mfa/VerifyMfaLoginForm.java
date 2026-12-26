package com.example.demo.account.mfa;

import jakarta.validation.constraints.NotBlank;

public record VerifyMfaLoginForm(@NotBlank String code) {

}
