package com.portal.college_portal.dto;
import jakarta.validation.constraints.*;

public class StudentRegisterDTO {
    @NotBlank(message = "Name is required") private String name;
    @NotBlank(message = "Email is required") @Email(message = "Invalid email format") private String email;
    @NotBlank(message = "Phone is required") private String phone;
    @NotBlank(message = "Password is required")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%^&+=!]).{8,}$",
             message = "Password must be 8+ chars with 1 uppercase, 1 number, 1 special character")
    private String password;
    @NotBlank(message = "Branch is required") private String branch;
    @NotNull(message = "Enrollment year is required") private Integer enrollmentYear;

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassword() { return password; }
    public String getBranch() { return branch; }
    public Integer getEnrollmentYear() { return enrollmentYear; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPassword(String password) { this.password = password; }
    public void setBranch(String branch) { this.branch = branch; }
    public void setEnrollmentYear(Integer enrollmentYear) { this.enrollmentYear = enrollmentYear; }
}
