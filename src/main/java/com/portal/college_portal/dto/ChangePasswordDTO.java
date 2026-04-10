package com.portal.college_portal.dto;
import jakarta.validation.constraints.*;

public class ChangePasswordDTO {
    @NotBlank(message = "Old password is required") private String oldPassword;
    @NotBlank(message = "New password is required")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%^&+=!]).{8,}$",
             message = "Password must be 8+ chars with 1 uppercase, 1 number, 1 special character")
    private String newPassword;

    public String getOldPassword() { return oldPassword; }
    public String getNewPassword() { return newPassword; }
    public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
