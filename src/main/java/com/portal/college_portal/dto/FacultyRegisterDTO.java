package com.portal.college_portal.dto;
import jakarta.validation.constraints.*;

public class FacultyRegisterDTO {
    @NotBlank(message = "Name is required") private String name;
    @NotBlank(message = "Email is required") @Email(message = "Invalid email format") private String email;
    @NotBlank(message = "Phone is required") private String phone;
    @NotBlank(message = "Password is required")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%^&+=!]).{8,}$",
             message = "Password must be 8+ chars with 1 uppercase, 1 number, 1 special character")
    private String password;
    @NotBlank(message = "Department is required") private String department;
    @NotBlank(message = "Designation is required") private String designation;

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public String getDepartment() { return department; }
    public String getDesignation() { return designation; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPassword(String password) { this.password = password; }
    public void setDepartment(String department) { this.department = department; }
    public void setDesignation(String designation) { this.designation = designation; }
}
