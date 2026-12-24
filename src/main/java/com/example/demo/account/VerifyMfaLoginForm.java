package com.example.demo.account;

import jakarta.validation.constraints.NotBlank;

public record VerifyMfaLoginForm(@NotBlank String code) {

}
