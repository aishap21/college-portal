package com.portal.college_portal.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance")
public class Attendance {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne @JoinColumn(name = "course_id")
    private Course course;

    @Column(name = "class_date")
    private LocalDate classDate;

    @Column(length = 20)
    private String status;

    @ManyToOne @JoinColumn(name = "marked_by")
    private FacultyPersonal markedBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public LocalDate getClassDate() { return classDate; }
    public String getStatus() { return status; }
    public FacultyPersonal getMarkedBy() { return markedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setStudent(Student student) { this.student = student; }
    public void setCourse(Course course) { this.course = course; }
    public void setClassDate(LocalDate classDate) { this.classDate = classDate; }
    public void setStatus(String status) { this.status = status; }
    public void setMarkedBy(FacultyPersonal markedBy) { this.markedBy = markedBy; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
