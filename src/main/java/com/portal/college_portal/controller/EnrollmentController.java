package com.portal.college_portal.controller;

import com.portal.college_portal.entity.Course;
import com.portal.college_portal.entity.Enrollment;
import com.portal.college_portal.entity.Student;
import com.portal.college_portal.exception.ResourceNotFoundException;
import com.portal.college_portal.repository.CourseRepository;
import com.portal.college_portal.repository.EnrollmentRepository;
import com.portal.college_portal.repository.StudentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/enrollments")
@Tag(name = "Enrollment", description = "Student enrolls in courses and views their current enrollments.")
@SecurityRequirement(name = "bearerAuth")
public class EnrollmentController {

    @Autowired private EnrollmentRepository enrollmentRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private CourseRepository courseRepo;

    @Operation(
        summary = "Enroll in a course (Student only)",
        description = "Student enrolls into a course. Body: { courseId, semester, academicYear }. " +
                      "Cannot enroll twice in the same course."
    )
    @PostMapping
    public ResponseEntity<?> enroll(@RequestBody Map<String, Object> body,
                                    Authentication auth) {
        String email = auth.getName();
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Long courseId = Long.valueOf(body.get("courseId").toString());
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (enrollmentRepo.existsByStudentIdAndCourseId(student.getId(), courseId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Already enrolled in this course"));
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setSubject(course.getSubject());
        enrollment.setCourse(course);
        enrollment.setSemester(Integer.valueOf(body.get("semester").toString()));
        enrollment.setAcademicYear(Integer.valueOf(body.get("academicYear").toString()));
        enrollment.setStatus("ACTIVE");
        enrollmentRepo.save(enrollment);

        return ResponseEntity.ok(Map.of(
                "message", "Enrolled successfully",
                "enrollmentId", enrollment.getId()
        ));
    }

    @Operation(
        summary = "View my enrollments (Student only)",
        description = "Returns all courses the logged-in student is currently enrolled in."
    )
    @GetMapping("/my")
    public ResponseEntity<?> myEnrollments(Authentication auth) {
        String email = auth.getName();
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        List<Enrollment> list = enrollmentRepo.findByStudentId(student.getId());
        return ResponseEntity.ok(list);
    }

    @Operation(
        summary = "View all students enrolled in a course (Faculty/Admin only)",
        description = "Returns the list of all students enrolled in a specific course."
    )
    @GetMapping("/course/{courseId}")
    public ResponseEntity<?> courseEnrollments(@PathVariable Long courseId) {
        List<Enrollment> list = enrollmentRepo.findByCourseId(courseId);
        return ResponseEntity.ok(list);
    }
}
