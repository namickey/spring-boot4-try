package com.example.demo.account;

import org.hibernate.validator.constraints.Length;

import com.example.demo.core.validator.CharTypes;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EditPasswordForm(

        @NotBlank @Length(min = 4, max = 30) @CharTypes String password,

        @NotBlank @Length(min = 4, max = 30) @CharTypes String newPassword,

        @NotBlank @Length(min = 4, max = 30) @CharTypes String reNewPassword,

        @NotNull Integer versionNo

) {
    @AssertTrue(message = "{ME001}")
    public boolean isSamePassword() {
        return newPassword != null && newPassword.equals(reNewPassword);
    }

    public EditPasswordDto toEditPasswordDto(String username) {
        EditPasswordDto dto = new EditPasswordDto(username, password, newPassword, versionNo);
        return dto;
    }

    @Override
    public String toString() {
        return "EditPasswordForm[versionNo=" + versionNo + "]";
    }
}
