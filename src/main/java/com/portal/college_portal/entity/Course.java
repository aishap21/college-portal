package com.portal.college_portal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "course")
public class Course {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "faculty_id")
    private FacultyPersonal faculty;

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject;

    private Integer semester;

    @Column(length = 10)
    private String section;

    @Column(name = "academic_year")
    private Integer academicYear;

    @Column(name = "total_classes")
    private Integer totalClasses;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public FacultyPersonal getFaculty() { return faculty; }
    public Subject getSubject() { return subject; }
    public Integer getSemester() { return semester; }
    public String getSection() { return section; }
    public Integer getAcademicYear() { return academicYear; }
    public Integer getTotalClasses() { return totalClasses; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setFaculty(FacultyPersonal faculty) { this.faculty = faculty; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public void setSection(String section) { this.section = section; }
    public void setAcademicYear(Integer academicYear) { this.academicYear = academicYear; }
    public void setTotalClasses(Integer totalClasses) { this.totalClasses = totalClasses; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
