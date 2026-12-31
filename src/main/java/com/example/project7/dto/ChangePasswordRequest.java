package com.example.project7.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @JsonProperty("old_password")
        @JsonAlias({"OLD_PASSWORD", "OldPassword"})
        @NotBlank String oldPassword,

        @JsonProperty("new_password")
        @JsonAlias({"NEW_PASSWORD", "NewPassword"})
        @NotBlank @Size(min = 8, max = 72) String newPassword,

        @JsonProperty("confirm_new_password")
        @JsonAlias({"CONFIRM_NEW_PASSWORD", "ConfirmNewPassword"})
        @NotBlank String confirmNewPassword)
{
    @JsonIgnore
    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordConfirmed()
    {
        return newPassword != null && newPassword.equals(confirmNewPassword);
    }
}
/*
{
    "old_password": "swathi@123",
    "new_password": "swathi@456",
    "confirm_new_password": "swathi@456"
}
 */