package com.portal.college_portal.controller;

import com.portal.college_portal.entity.Subject;
import com.portal.college_portal.repository.SubjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@Tag(name = "Subjects", description = "Admin adds subjects. Everyone can view them.")
@SecurityRequirement(name = "bearerAuth")
public class SubjectController {

    @Autowired
    private SubjectRepository subjectRepo;

    @Operation(
        summary = "Add a new subject (Admin only)",
        description = "Creates a subject like CS101. Body: { subjectCode, subjectName, branch, semester, credits, theoryMarks, practicalMarks }"
    )
    @PostMapping
    public ResponseEntity<?> addSubject(@RequestBody Subject subject) {
        Subject saved = subjectRepo.save(subject);
        return ResponseEntity.ok(saved);
    }

    @Operation(
        summary = "Get all subjects",
        description = "Returns every subject in the system."
    )
    @GetMapping
    public ResponseEntity<List<Subject>> getAllSubjects() {
        return ResponseEntity.ok(subjectRepo.findAll());
    }

    @Operation(
        summary = "Get subjects by branch and semester",
        description = "Filter subjects. Example: GET /api/subjects/branch/CSE/semester/3"
    )
    @GetMapping("/branch/{branch}/semester/{semester}")
    public ResponseEntity<List<Subject>> getByBranchAndSemester(
            @PathVariable String branch,
            @PathVariable Integer semester) {
        return ResponseEntity.ok(subjectRepo.findByBranchAndSemester(branch, semester));
    }
}
