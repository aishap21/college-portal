package com.portal.college_portal.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "student")
public class Student {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "roll_number", unique = true, length = 20) private String rollNumber;
    @Column(nullable = false, length = 100) private String name;
    @Column(unique = true, nullable = false, length = 100) private String email;
    @Column(length = 15) private String phone;
    @Column(name = "password_hash", nullable = false, length = 255) private String passwordHash;
    @Column(length = 50) private String branch;
    private Integer semester;
    @Column(name = "enrollment_year") private Integer enrollmentYear;
    private LocalDate dob;
    @Column(columnDefinition = "TEXT") private String address;
    @Column(length = 50) private String city;
    @Column(length = 10) private String pincode;
    @Column(name = "created_at") private LocalDateTime createdAt;
    @Column(name = "updated_at") private LocalDateTime updatedAt;

    @PrePersist public void prePersist() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }
    @PreUpdate  public void preUpdate()  { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getRollNumber() { return rollNumber; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPasswordHash() { return passwordHash; }
    public String getBranch() { return branch; }
    public Integer getSemester() { return semester; }
    public Integer getEnrollmentYear() { return enrollmentYear; }
    public LocalDate getDob() { return dob; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getPincode() { return pincode; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setBranch(String branch) { this.branch = branch; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public void setEnrollmentYear(Integer enrollmentYear) { this.enrollmentYear = enrollmentYear; }
    public void setDob(LocalDate dob) { this.dob = dob; }
    public void setAddress(String address) { this.address = address; }
    public void setCity(String city) { this.city = city; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
