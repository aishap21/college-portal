package com.portal.college_portal.controller;

import com.portal.college_portal.dto.*;
import com.portal.college_portal.exception.UnauthorizedException;
import com.portal.college_portal.service.AuthService;
import com.portal.college_portal.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Register, Login and Password management for Student, Faculty and Admin")
public class AuthController {

    @Autowired private AuthService authService;
    @Autowired private JwtUtil jwtUtil;

    @Operation(
        summary = "Register a new student",
        description = "Creates a student account. Password must be 8+ chars with 1 uppercase, 1 number, 1 special character."
    )
    @PostMapping("/student/register")
    public ResponseEntity<?> registerStudent(@Valid @RequestBody StudentRegisterDTO dto) {
        return ResponseEntity.ok(authService.registerStudent(dto));
    }

    @Operation(
        summary = "Register a new faculty member",
        description = "Creates a faculty account with department and designation."
    )
    @PostMapping("/faculty/register")
    public ResponseEntity<?> registerFaculty(@Valid @RequestBody FacultyRegisterDTO dto) {
        return ResponseEntity.ok(authService.registerFaculty(dto));
    }

    @Operation(
        summary = "Register a new admin",
        description = "Creates an admin account. Role can be SuperAdmin, Admin or Accountant."
    )
    @PostMapping("/admin/register")
    public ResponseEntity<?> registerAdmin(@Valid @RequestBody AdminRegisterDTO dto) {
        return ResponseEntity.ok(authService.registerAdmin(dto));
    }

    @Operation(
        summary = "Student login",
        description = "Returns a JWT token. Copy the token value and click Authorize at the top to use protected APIs."
    )
    @PostMapping("/student/login")
    public ResponseEntity<?> loginStudent(@Valid @RequestBody LoginDTO dto) {
        return ResponseEntity.ok(authService.loginStudent(dto));
    }

    @Operation(
        summary = "Faculty login",
        description = "Returns a JWT token for faculty. Use it in the Authorize button."
    )
    @PostMapping("/faculty/login")
    public ResponseEntity<?> loginFaculty(@Valid @RequestBody LoginDTO dto) {
        return ResponseEntity.ok(authService.loginFaculty(dto));
    }

    @Operation(
        summary = "Admin login",
        description = "Returns a JWT token for admin. Use it in the Authorize button."
    )
    @PostMapping("/admin/login")
    public ResponseEntity<?> loginAdmin(@Valid @RequestBody LoginDTO dto) {
        return ResponseEntity.ok(authService.loginAdmin(dto));
    }

    @Operation(
        summary = "Forgot password - send reset token to email",
        description = "Sends a password reset token to the registered email. Token expires in 15 minutes."
    )
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordDTO dto) {
        authService.forgotPassword(dto);
        return ResponseEntity.ok(Map.of("message", "Reset link sent to email"));
    }

    @Operation(
        summary = "Reset password using token from email",
        description = "Use the token received in email to set a new password."
    )
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
        authService.resetPassword(dto);
        return ResponseEntity.ok(Map.of("message", "Password reset successful"));
    }

    @Operation(
        summary = "Change password (JWT required)",
        description = "Logged-in user can change their password by providing old and new password."
    )
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @Valid @RequestBody ChangePasswordDTO dto,
            HttpServletRequest request) {
        String token = extractToken(request);
        String email = jwtUtil.getEmailFromToken(token);
        String role  = jwtUtil.getRoleFromToken(token);
        authService.changePassword(email, role, dto);
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        throw new UnauthorizedException("No token provided");
    }
}
