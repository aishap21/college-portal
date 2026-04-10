

package com.portal.college_portal.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "announcement")
public class Announcement {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private Admin createdBy;

    @Column(name = "target_audience", length = 50)
    private String targetAudience; 

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "expires_at")
    private LocalDate expiresAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }

   
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Admin getCreatedBy() { return createdBy; }
    public String getTargetAudience() { return targetAudience; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDate getExpiresAt() { return expiresAt; }


    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setCreatedBy(Admin createdBy) { this.createdBy = createdBy; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setExpiresAt(LocalDate expiresAt) { this.expiresAt = expiresAt; }
}