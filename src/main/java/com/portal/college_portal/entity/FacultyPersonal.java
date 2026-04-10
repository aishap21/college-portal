package com.portal.college_portal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "faculty_personal")
public class FacultyPersonal {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 100) private String name;
    @Column(unique = true, nullable = false, length = 100) private String email;
    @Column(length = 15) private String phone;
    @Column(name = "password_hash", nullable = false, length = 255) private String passwordHash;
    @Column(length = 50) private String designation;
    @Column(length = 50) private String department;
    @Column(length = 100) private String qualification;
    @Column(name = "experience_years") private Integer experienceYears;
    @Column(name = "created_at") private LocalDateTime createdAt;

    @PrePersist public void prePersist() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPasswordHash() { return passwordHash; }
    public String getDesignation() { return designation; }
    public String getDepartment() { return department; }
    public String getQualification() { return qualification; }
    public Integer getExperienceYears() { return experienceYears; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setDesignation(String designation) { this.designation = designation; }
    public void setDepartment(String department) { this.department = department; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
