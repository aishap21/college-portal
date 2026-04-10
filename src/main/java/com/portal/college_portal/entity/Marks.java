package com.portal.college_portal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "marks")
public class Marks {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne @JoinColumn(name = "subject_id")
    private Subject subject;

    @ManyToOne @JoinColumn(name = "course_id")
    private Course course;

    @Column(name = "theory_marks")
    private Integer theoryMarks;

    @Column(name = "practical_marks")
    private Integer practicalMarks;

    @Column(name = "total_marks")
    private Integer totalMarks;

    @Column(length = 5)
    private String grade;

    private Integer semester;

    @Column(name = "academic_year")
    private Integer academicYear;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist @PreUpdate
    public void preUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Subject getSubject() { return subject; }
    public Course getCourse() { return course; }
    public Integer getTheoryMarks() { return theoryMarks; }
    public Integer getPracticalMarks() { return practicalMarks; }
    public Integer getTotalMarks() { return totalMarks; }
    public String getGrade() { return grade; }
    public Integer getSemester() { return semester; }
    public Integer getAcademicYear() { return academicYear; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setStudent(Student student) { this.student = student; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public void setCourse(Course course) { this.course = course; }
    public void setTheoryMarks(Integer theoryMarks) { this.theoryMarks = theoryMarks; }
    public void setPracticalMarks(Integer practicalMarks) { this.practicalMarks = practicalMarks; }
    public void setTotalMarks(Integer totalMarks) { this.totalMarks = totalMarks; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public void setAcademicYear(Integer academicYear) { this.academicYear = academicYear; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
