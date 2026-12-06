package com.example.demo.account;

public record EditPasswordDto(
        String username,
        String password,
        String newPassword,
        Integer versionNo

) {
}
