package com.portal.college_portal.entity;



import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fee_structure")
public class FeeStructure {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50)
    private String branch;

    private Integer semester;

    @Column(name = "tuition_fee", precision = 10, scale = 2)
    private BigDecimal tuitionFee;

    @Column(name = "hostel_fee", precision = 10, scale = 2)
    private BigDecimal hostelFee;

    @Column(name = "library_fee", precision = 10, scale = 2)
    private BigDecimal libraryFee;

    @Column(name = "lab_fee", precision = 10, scale = 2)
    private BigDecimal labFee;

    @Column(name = "total_fee", precision = 10, scale = 2)
    private BigDecimal totalFee;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }

   
    public Long getId() { return id; }
    public String getBranch() { return branch; }
    public Integer getSemester() { return semester; }
    public BigDecimal getTuitionFee() { return tuitionFee; }
    public BigDecimal getHostelFee() { return hostelFee; }
    public BigDecimal getLibraryFee() { return libraryFee; }
    public BigDecimal getLabFee() { return labFee; }
    public BigDecimal getTotalFee() { return totalFee; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    
    public void setId(Long id) { this.id = id; }
    public void setBranch(String branch) { this.branch = branch; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public void setTuitionFee(BigDecimal tuitionFee) { this.tuitionFee = tuitionFee; }
    public void setHostelFee(BigDecimal hostelFee) { this.hostelFee = hostelFee; }
    public void setLibraryFee(BigDecimal libraryFee) { this.libraryFee = libraryFee; }
    public void setLabFee(BigDecimal labFee) { this.labFee = labFee; }
    public void setTotalFee(BigDecimal totalFee) { this.totalFee = totalFee; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}