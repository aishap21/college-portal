package com.portal.college_portal.controller;

import com.portal.college_portal.entity.Attendance;
import com.portal.college_portal.entity.Course;
import com.portal.college_portal.entity.FacultyPersonal;
import com.portal.college_portal.entity.Student;
import com.portal.college_portal.exception.ResourceNotFoundException;
import com.portal.college_portal.repository.AttendanceRepository;
import com.portal.college_portal.repository.CourseRepository;
import com.portal.college_portal.repository.FacultyRepository;
import com.portal.college_portal.repository.StudentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@Tag(name = "Attendance", description = "Faculty marks attendance. Students view their own attendance percentage.")
@SecurityRequirement(name = "bearerAuth")
public class AttendanceController {

    @Autowired private AttendanceRepository attendanceRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private CourseRepository courseRepo;
    @Autowired private FacultyRepository facultyRepo;

    @Operation(
        summary = "Mark attendance for a student (Faculty only)",
        description = "Faculty marks one student's attendance for a specific date. " +
                      "Body: { studentId, courseId, classDate: YYYY-MM-DD, status: PRESENT/ABSENT/LEAVE }"
    )
    @PostMapping("/mark")
    public ResponseEntity<?> markAttendance(@RequestBody Map<String, Object> body,
                                            Authentication auth) {
        String facultyEmail = auth.getName();
        FacultyPersonal faculty = facultyRepo.findByEmail(facultyEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found"));

        Long studentId = Long.valueOf(body.get("studentId").toString());
        Long courseId  = Long.valueOf(body.get("courseId").toString());

        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Attendance att = new Attendance();
        att.setStudent(student);
        att.setCourse(course);
        att.setClassDate(LocalDate.parse(body.get("classDate").toString()));
        att.setStatus(body.get("status").toString());
        att.setMarkedBy(faculty);
        attendanceRepo.save(att);

        return ResponseEntity.ok(Map.of("message", "Attendance marked successfully"));
    }

    @Operation(
        summary = "View my attendance percentage for a course (Student only)",
        description = "Returns present count, total classes and attendance percentage for a specific course. " +
                      "Example: GET /api/attendance/my/course/1"
    )
    @GetMapping("/my/course/{courseId}")
    public ResponseEntity<?> myAttendance(@PathVariable Long courseId, Authentication auth) {
        String email = auth.getName();
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Long present = attendanceRepo.countPresent(student.getId(), courseId);
        Long total   = attendanceRepo.countTotal(student.getId(), courseId);
        double percentage = total == 0 ? 0.0 : (present * 100.0 / total);

        return ResponseEntity.ok(Map.of(
                "studentId",  student.getId(),
                "courseId",   courseId,
                "present",    present,
                "total",      total,
                "percentage", String.format("%.2f%%", percentage)
        ));
    }

    @Operation(
        summary = "View all attendance records for a course (Faculty/Admin only)",
        description = "Returns every attendance entry for a given course across all students and all dates."
    )
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Attendance>> courseAttendance(@PathVariable Long courseId) {
        return ResponseEntity.ok(
                attendanceRepo.findAll().stream()
                        .filter(a -> a.getCourse().getId().equals(courseId))
                        .toList()
        );
    }
}
