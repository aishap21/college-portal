package com.portal.college_portal.repository;

import com.portal.college_portal.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByFacultyId(Long facultyId);
    List<Course> findBySemesterAndAcademicYear(Integer semester, Integer academicYear);
}
