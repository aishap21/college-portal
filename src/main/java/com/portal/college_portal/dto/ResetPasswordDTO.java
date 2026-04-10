package com.portal.college_portal.dto;
import jakarta.validation.constraints.*;

public class ResetPasswordDTO {
    @NotBlank(message = "Token is required") private String token;
    @NotBlank(message = "New password is required")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%^&+=!]).{8,}$",
             message = "Password must be 8+ chars with 1 uppercase, 1 number, 1 special character")
    private String newPassword;

    public String getToken() { return token; }
    public String getNewPassword() { return newPassword; }
    public void setToken(String token) { this.token = token; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
