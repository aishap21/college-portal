package com.portal.college_portal.controller;

import com.portal.college_portal.dto.UpdateProfileDTO;
import com.portal.college_portal.exception.UnauthorizedException;
import com.portal.college_portal.service.AuthService;
import com.portal.college_portal.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
@Tag(name = "Student Profile", description = "View and update student profile. Requires STUDENT role JWT token.")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    @Autowired private AuthService authService;
    @Autowired private JwtUtil jwtUtil;

    @Operation(
        summary = "Get my profile",
        description = "Returns the logged-in student's full profile including branch, semester, roll number etc."
    )
    @GetMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> getProfile(HttpServletRequest request) {
        String email = getEmailFromRequest(request);
        return ResponseEntity.ok(authService.getStudentProfile(email));
    }

    @Operation(
        summary = "Update my profile",
        description = "Update allowed fields: phone, address, city, pincode. Other fields like email/branch cannot be changed."
    )
    @PutMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> updateProfile(
            @Valid @RequestBody UpdateProfileDTO dto,
            HttpServletRequest request) {
        String email = getEmailFromRequest(request);
        return ResponseEntity.ok(authService.updateStudentProfile(email, dto));
    }

    private String getEmailFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return jwtUtil.getEmailFromToken(header.substring(7));
        }
        throw new UnauthorizedException("No token provided");
    }
}
