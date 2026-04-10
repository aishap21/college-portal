package com.portal.college_portal.controller;

import com.portal.college_portal.entity.Course;
import com.portal.college_portal.entity.Marks;
import com.portal.college_portal.entity.Student;
import com.portal.college_portal.entity.Subject;
import com.portal.college_portal.exception.ResourceNotFoundException;
import com.portal.college_portal.repository.CourseRepository;
import com.portal.college_portal.repository.MarksRepository;
import com.portal.college_portal.repository.StudentRepository;
import com.portal.college_portal.repository.SubjectRepository;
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
@RequestMapping("/api/marks")
@Tag(name = "Marks", description = "Faculty enters marks. Grade is auto-calculated. Students view their marksheet.")
@SecurityRequirement(name = "bearerAuth")
public class MarksController {

    @Autowired private MarksRepository marksRepo;
    @Autowired private StudentRepository studentRepo;
    @Autowired private SubjectRepository subjectRepo;
    @Autowired private CourseRepository courseRepo;

    private String calculateGrade(int total) {
        if (total >= 90) return "A+";
        if (total >= 80) return "A";
        if (total >= 70) return "B+";
        if (total >= 60) return "B";
        if (total >= 50) return "C";
        if (total >= 40) return "D";
        return "F";
    }

    @Operation(
        summary = "Add marks for a student - grade is auto-calculated (Faculty only)",
        description = "Faculty enters theory and practical marks. Total and grade (A+/A/B+/B/C/D/F) are calculated automatically. " +
                      "Body: { studentId, subjectId, courseId, theoryMarks, practicalMarks, semester, academicYear }"
    )
    @PostMapping
    public ResponseEntity<?> addMarks(@RequestBody Map<String, Object> body) {
        Long studentId = Long.valueOf(body.get("studentId").toString());
        Long subjectId = Long.valueOf(body.get("subjectId").toString());
        Long courseId  = Long.valueOf(body.get("courseId").toString());
        int theory     = Integer.parseInt(body.get("theoryMarks").toString());
        int practical  = Integer.parseInt(body.get("practicalMarks").toString());
        int total      = theory + practical;

        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        Course course   = courseRepo.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Marks marks = new Marks();
        marks.setStudent(student);
        marks.setSubject(subject);
        marks.setCourse(course);
        marks.setTheoryMarks(theory);
        marks.setPracticalMarks(practical);
        marks.setTotalMarks(total);
        marks.setGrade(calculateGrade(total));
        marks.setSemester(Integer.parseInt(body.get("semester").toString()));
        marks.setAcademicYear(Integer.parseInt(body.get("academicYear").toString()));
        marksRepo.save(marks);

        return ResponseEntity.ok(Map.of(
                "message",   "Marks saved successfully",
                "total",     total,
                "grade",     marks.getGrade()
        ));
    }

    @Operation(
        summary = "View my complete marksheet (Student only)",
        description = "Returns all marks for every subject the logged-in student has taken."
    )
    @GetMapping("/my")
    public ResponseEntity<?> myMarks(Authentication auth) {
        String email = auth.getName();
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        List<Marks> list = marksRepo.findByStudentId(student.getId());
        return ResponseEntity.ok(list);
    }

    @Operation(
        summary = "View marks by semester (Student only)",
        description = "Returns marks for a specific semester. Example: GET /api/marks/my/semester/3"
    )
    @GetMapping("/my/semester/{semester}")
    public ResponseEntity<?> myMarksBySemester(@PathVariable Integer semester,
                                                Authentication auth) {
        String email = auth.getName();
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        List<Marks> list = marksRepo.findByStudentIdAndSemester(student.getId(), semester);
        return ResponseEntity.ok(list);
    }
}
