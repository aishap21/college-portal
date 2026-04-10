package com.portal.college_portal.service;

import com.portal.college_portal.dto.*;
import com.portal.college_portal.entity.*;
import com.portal.college_portal.exception.*;
import com.portal.college_portal.repository.*;
import com.portal.college_portal.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired private StudentRepository studentRepo;
    @Autowired private FacultyRepository facultyRepo;
    @Autowired private AdminRepository adminRepo;
    @Autowired private PasswordResetTokenRepository resetTokenRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public Object registerStudent(StudentRegisterDTO dto) {
        if (studentRepo.findByEmail(dto.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("Email already registered");
        }
        Student student = new Student();
        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        student.setPasswordHash(encoder.encode(dto.getPassword()));
        student.setBranch(dto.getBranch());
        student.setEnrollmentYear(dto.getEnrollmentYear());
        studentRepo.save(student);

        Map<String, Object> response = new HashMap<>();
        response.put("id", student.getId());
        response.put("name", student.getName());
        response.put("email", student.getEmail());
        response.put("role", "STUDENT");
        response.put("message", "Registration successful. Please login.");
        return response;
    }

    @Override
    public Object registerFaculty(FacultyRegisterDTO dto) {
        if (facultyRepo.findByEmail(dto.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("Email already registered");
        }
        FacultyPersonal faculty = new FacultyPersonal();
        faculty.setName(dto.getName());
        faculty.setEmail(dto.getEmail());
        faculty.setPhone(dto.getPhone());
        faculty.setPasswordHash(encoder.encode(dto.getPassword()));
        faculty.setDepartment(dto.getDepartment());
        faculty.setDesignation(dto.getDesignation());
        facultyRepo.save(faculty);

        Map<String, Object> response = new HashMap<>();
        response.put("id", faculty.getId());
        response.put("name", faculty.getName());
        response.put("email", faculty.getEmail());
        response.put("role", "FACULTY");
        response.put("message", "Registration successful. Please login.");
        return response;
    }

    @Override
    public Object registerAdmin(AdminRegisterDTO dto) {
        if (adminRepo.findByEmail(dto.getEmail()).isPresent()) {
            throw new UserAlreadyExistsException("Email already registered");
        }
        Admin admin = new Admin();
        admin.setName(dto.getName());
        admin.setEmail(dto.getEmail());
        admin.setPhone(dto.getPhone());
        admin.setPasswordHash(encoder.encode(dto.getPassword()));
        admin.setRole(dto.getRole());
        adminRepo.save(admin);

        Map<String, Object> response = new HashMap<>();
        response.put("id", admin.getId());
        response.put("name", admin.getName());
        response.put("email", admin.getEmail());
        response.put("role", admin.getRole());
        response.put("message", "Registration successful. Please login.");
        return response;
    }

    @Override
    public JwtResponseDTO loginStudent(LoginDTO dto) {
        Student student = studentRepo.findByEmail(dto.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        if (!encoder.matches(dto.getPassword(), student.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(student.getId(), student.getEmail(), "STUDENT");
        return new JwtResponseDTO(token, student.getId(), student.getEmail(), student.getName(), "STUDENT");
    }

    @Override
    public JwtResponseDTO loginFaculty(LoginDTO dto) {
        FacultyPersonal faculty = facultyRepo.findByEmail(dto.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        if (!encoder.matches(dto.getPassword(), faculty.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(faculty.getId(), faculty.getEmail(), "FACULTY");
        return new JwtResponseDTO(token, faculty.getId(), faculty.getEmail(), faculty.getName(), "FACULTY");
    }

    @Override
    public JwtResponseDTO loginAdmin(LoginDTO dto) {
        Admin admin = adminRepo.findByEmail(dto.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        if (!encoder.matches(dto.getPassword(), admin.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());
        return new JwtResponseDTO(token, admin.getId(), admin.getEmail(), admin.getName(), admin.getRole());
    }

    @Override
    public void forgotPassword(ForgotPasswordDTO dto) {
        String email    = dto.getEmail();
        String userType = dto.getUserType().toUpperCase();

        boolean exists = switch (userType) {
            case "STUDENT" -> studentRepo.findByEmail(email).isPresent();
            case "FACULTY" -> facultyRepo.findByEmail(email).isPresent();
            case "ADMIN"   -> adminRepo.findByEmail(email).isPresent();
            default -> throw new ResourceNotFoundException("Invalid user type");
        };

        if (!exists) return;

        resetTokenRepo.deleteExpiredTokens(LocalDateTime.now());

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(UUID.randomUUID().toString());
        resetToken.setEmail(email);
        resetToken.setUserType(userType);
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        resetTokenRepo.save(resetToken);

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(fromEmail);
        mail.setTo(email);
        mail.setSubject("College Portal - Password Reset");
        mail.setText("Your password reset token is: " + resetToken.getToken()
                + "\n\nThis token expires in 15 minutes."
                + "\n\nPOST to /api/auth/reset-password with { \"token\": \"<token>\", \"newPassword\": \"<pwd>\" }");
        mailSender.send(mail);
    }

    @Override
    public void resetPassword(ResetPasswordDTO dto) {
        PasswordResetToken resetToken = resetTokenRepo.findByToken(dto.getToken())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid or expired reset token"));

        if (resetToken.isUsed()) {
            throw new InvalidCredentialsException("Token has already been used");
        }
        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidCredentialsException("Reset token has expired");
        }

        String email   = resetToken.getEmail();
        String encoded = encoder.encode(dto.getNewPassword());

        switch (resetToken.getUserType()) {
            case "STUDENT" -> {
                Student s = studentRepo.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
                s.setPasswordHash(encoded);
                studentRepo.save(s);
            }
            case "FACULTY" -> {
                FacultyPersonal f = facultyRepo.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("Faculty not found"));
                f.setPasswordHash(encoded);
                facultyRepo.save(f);
            }
            case "ADMIN" -> {
                Admin a = adminRepo.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));
                a.setPasswordHash(encoded);
                adminRepo.save(a);
            }
        }

        resetToken.setUsed(true);
        resetTokenRepo.save(resetToken);
    }

    @Override
    public void changePassword(String email, String userType, ChangePasswordDTO dto) {
        String currentHash = switch (userType) {
            case "STUDENT" -> studentRepo.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"))
                    .getPasswordHash();
            case "FACULTY" -> facultyRepo.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("Faculty not found"))
                    .getPasswordHash();
            case "ADMIN"   -> adminRepo.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("Admin not found"))
                    .getPasswordHash();
            default -> throw new InvalidCredentialsException("Invalid user type");
        };

        if (!encoder.matches(dto.getOldPassword(), currentHash)) {
            throw new InvalidCredentialsException("Old password is incorrect");
        }

        String newHash = encoder.encode(dto.getNewPassword());

        switch (userType) {
            case "STUDENT" -> {
                Student s = studentRepo.findByEmail(email).get();
                s.setPasswordHash(newHash);
                studentRepo.save(s);
            }
            case "FACULTY" -> {
                FacultyPersonal f = facultyRepo.findByEmail(email).get();
                f.setPasswordHash(newHash);
                facultyRepo.save(f);
            }
            case "ADMIN" -> {
                Admin a = adminRepo.findByEmail(email).get();
                a.setPasswordHash(newHash);
                adminRepo.save(a);
            }
        }
    }

    @Override
    public Object getStudentProfile(String email) {
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Map<String, Object> profile = new HashMap<>();
        profile.put("id",             student.getId());
        profile.put("rollNumber",     student.getRollNumber());
        profile.put("name",           student.getName());
        profile.put("email",          student.getEmail());
        profile.put("phone",          student.getPhone());
        profile.put("branch",         student.getBranch());
        profile.put("semester",       student.getSemester());
        profile.put("enrollmentYear", student.getEnrollmentYear());
        profile.put("dob",            student.getDob());
        profile.put("address",        student.getAddress());
        profile.put("city",           student.getCity());
        profile.put("pincode",        student.getPincode());
        return profile;
    }

    @Override
    public Object updateStudentProfile(String email, UpdateProfileDTO dto) {
        Student student = studentRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (dto.getPhone()   != null) student.setPhone(dto.getPhone());
        if (dto.getAddress() != null) student.setAddress(dto.getAddress());
        if (dto.getCity()    != null) student.setCity(dto.getCity());
        if (dto.getPincode() != null) student.setPincode(dto.getPincode());
        studentRepo.save(student);

        return Map.of("message", "Profile updated successfully");
    }
}
