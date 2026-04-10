package com.portal.college_portal.service;

import com.portal.college_portal.dto.*;

public interface AuthService {
    Object registerStudent(StudentRegisterDTO dto);
    Object registerFaculty(FacultyRegisterDTO dto);
    Object registerAdmin(AdminRegisterDTO dto);

    JwtResponseDTO loginStudent(LoginDTO dto);
    JwtResponseDTO loginFaculty(LoginDTO dto);
    JwtResponseDTO loginAdmin(LoginDTO dto);

    void forgotPassword(ForgotPasswordDTO dto);
    void resetPassword(ResetPasswordDTO dto);
    void changePassword(String email, String userType, ChangePasswordDTO dto);

    Object getStudentProfile(String email);
    Object updateStudentProfile(String email, UpdateProfileDTO dto);
}
