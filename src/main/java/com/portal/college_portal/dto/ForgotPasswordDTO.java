package com.portal.college_portal.dto;
import jakarta.validation.constraints.*;

public class ForgotPasswordDTO {
    @NotBlank(message = "Email is required") @Email(message = "Invalid email format") private String email;
    @NotBlank(message = "User type is required") private String userType;

    public String getEmail() { return email; }
    public String getUserType() { return userType; }
    public void setEmail(String email) { this.email = email; }
    public void setUserType(String userType) { this.userType = userType; }
}
