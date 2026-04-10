package com.portal.college_portal.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "subject")
public class Subject {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "subject_code", unique = true, length = 20)
    private String subjectCode;

    @Column(name = "subject_name", length = 100)
    private String subjectName;

    @Column(length = 50)
    private String branch;

    private Integer semester;
    private Integer credits;

    @Column(name = "theory_marks")
    private Integer theoryMarks;

    @Column(name = "practical_marks")
    private Integer practicalMarks;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getSubjectCode() { return subjectCode; }
    public String getSubjectName() { return subjectName; }
    public String getBranch() { return branch; }
    public Integer getSemester() { return semester; }
    public Integer getCredits() { return credits; }
    public Integer getTheoryMarks() { return theoryMarks; }
    public Integer getPracticalMarks() { return practicalMarks; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public void setBranch(String branch) { this.branch = branch; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public void setCredits(Integer credits) { this.credits = credits; }
    public void setTheoryMarks(Integer theoryMarks) { this.theoryMarks = theoryMarks; }
    public void setPracticalMarks(Integer practicalMarks) { this.practicalMarks = practicalMarks; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
