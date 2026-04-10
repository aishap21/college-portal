package com.portal.college_portal.dto;
import jakarta.validation.constraints.*;

public class LoginDTO {
    @NotBlank(message = "Email is required") @Email(message = "Invalid email format") private String email;
    @NotBlank(message = "Password is required") private String password;

    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
}
