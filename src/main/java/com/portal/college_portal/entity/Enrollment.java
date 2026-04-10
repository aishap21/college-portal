package com.portal.college_portal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "enrollment")
public class Enrollment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne @JoinColumn(name = "subject_id")
    private Subject subject;

    @ManyToOne @JoinColumn(name = "course_id")
    private Course course;

    private Integer semester;

    @Column(name = "academic_year")
    private Integer academicYear;

    @Column(length = 20)
    private String status;

    @Column(name = "enrolled_date")
    private LocalDateTime enrolledDate;

    @PrePersist
    public void prePersist() { enrolledDate = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Subject getSubject() { return subject; }
    public Course getCourse() { return course; }
    public Integer getSemester() { return semester; }
    public Integer getAcademicYear() { return academicYear; }
    public String getStatus() { return status; }
    public LocalDateTime getEnrolledDate() { return enrolledDate; }

    public void setId(Long id) { this.id = id; }
    public void setStudent(Student student) { this.student = student; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public void setCourse(Course course) { this.course = course; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public void setAcademicYear(Integer academicYear) { this.academicYear = academicYear; }
    public void setStatus(String status) { this.status = status; }
    public void setEnrolledDate(LocalDateTime enrolledDate) { this.enrolledDate = enrolledDate; }
}
