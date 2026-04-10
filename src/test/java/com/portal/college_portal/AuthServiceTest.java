package com.portal.college_portal;

import com.portal.college_portal.dto.*;
import com.portal.college_portal.entity.*;
import com.portal.college_portal.exception.*;
import com.portal.college_portal.repository.*;
import com.portal.college_portal.service.AuthServiceImpl;
import com.portal.college_portal.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @InjectMocks
    private AuthServiceImpl authService;

    @Mock private StudentRepository studentRepo;
    @Mock private FacultyRepository facultyRepo;
    @Mock private AdminRepository adminRepo;
    @Mock private PasswordResetTokenRepository resetTokenRepo;
    @Mock private PasswordEncoder encoder;
    @Mock private JwtUtil jwtUtil;
    @Mock private JavaMailSender mailSender;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    

    @Test
    void registerStudent_success_returnsResponseWithRoleStudent() {
        StudentRegisterDTO dto = new StudentRegisterDTO();
        dto.setName("Rahul Kumar");
        dto.setEmail("rahul@college.edu");
        dto.setPhone("9876543210");
        dto.setPassword("SecurePass@123");
        dto.setBranch("CSE");
        dto.setEnrollmentYear(2024);

        when(studentRepo.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(encoder.encode(dto.getPassword())).thenReturn("hashed_password");

        Student saved = new Student();
        saved.setId(1L);
        saved.setName(dto.getName());
        saved.setEmail(dto.getEmail());
        when(studentRepo.save(any(Student.class))).thenReturn(saved);

        Object result = authService.registerStudent(dto);

        assertNotNull(result);
        @SuppressWarnings("unchecked")
        Map<String, Object> response = (Map<String, Object>) result;
        assertEquals("STUDENT", response.get("role"));
        assertEquals("Registration successful. Please login.", response.get("message"));
        verify(studentRepo, times(1)).save(any(Student.class));
    }

    @Test
    void registerStudent_duplicateEmail_throwsUserAlreadyExistsException() {
        StudentRegisterDTO dto = new StudentRegisterDTO();
        dto.setEmail("existing@college.edu");

        when(studentRepo.findByEmail(dto.getEmail()))
                .thenReturn(Optional.of(new Student()));

        assertThrows(UserAlreadyExistsException.class,
                () -> authService.registerStudent(dto));

        verify(studentRepo, never()).save(any());
    }

    @Test
    void registerFaculty_success_returnsResponseWithRoleFaculty() {
        FacultyRegisterDTO dto = new FacultyRegisterDTO();
        dto.setName("Dr. Sharma");
        dto.setEmail("sharma@college.edu");
        dto.setPhone("9001234567");
        dto.setPassword("Faculty@123");
        dto.setDepartment("CSE");
        dto.setDesignation("Professor");

        when(facultyRepo.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(encoder.encode(dto.getPassword())).thenReturn("hashed");

        FacultyPersonal saved = new FacultyPersonal();
        saved.setId(1L);
        saved.setName(dto.getName());
        saved.setEmail(dto.getEmail());
        when(facultyRepo.save(any(FacultyPersonal.class))).thenReturn(saved);

        Object result = authService.registerFaculty(dto);

        assertNotNull(result);
        @SuppressWarnings("unchecked")
        Map<String, Object> response = (Map<String, Object>) result;
        assertEquals("FACULTY", response.get("role"));
    }

    

    @Test
    void loginStudent_correctCredentials_returnsJwtResponse() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("rahul@college.edu");
        dto.setPassword("SecurePass@123");

        Student student = new Student();
        student.setId(1L);
        student.setEmail(dto.getEmail());
        student.setName("Rahul Kumar");
        student.setPasswordHash("hashed_password");

        when(studentRepo.findByEmail(dto.getEmail())).thenReturn(Optional.of(student));
        when(encoder.matches(dto.getPassword(), student.getPasswordHash())).thenReturn(true);
        when(jwtUtil.generateToken(1L, dto.getEmail(), "STUDENT")).thenReturn("mock.jwt.token");

        JwtResponseDTO response = authService.loginStudent(dto);

        assertNotNull(response);
        assertEquals("mock.jwt.token", response.getToken());
        assertEquals("Bearer", response.getType());
        assertEquals("STUDENT", response.getRole());
        assertEquals("rahul@college.edu", response.getEmail());
    }

    @Test
    void loginStudent_wrongPassword_throwsInvalidCredentialsException() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("rahul@college.edu");
        dto.setPassword("WrongPass@123");

        Student student = new Student();
        student.setPasswordHash("hashed_correct_password");

        when(studentRepo.findByEmail(dto.getEmail())).thenReturn(Optional.of(student));
        when(encoder.matches(dto.getPassword(), student.getPasswordHash())).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.loginStudent(dto));
    }

    @Test
    void loginStudent_emailNotFound_throwsInvalidCredentialsException() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("ghost@college.edu");
        dto.setPassword("Pass@123");

        when(studentRepo.findByEmail(dto.getEmail())).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.loginStudent(dto));
    }

    @Test
    void loginFaculty_correctCredentials_returnsJwtResponse() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("sharma@college.edu");
        dto.setPassword("Faculty@123");

        FacultyPersonal faculty = new FacultyPersonal();
        faculty.setId(2L);
        faculty.setEmail(dto.getEmail());
        faculty.setName("Dr. Sharma");
        faculty.setPasswordHash("hashed_faculty_pass");

        when(facultyRepo.findByEmail(dto.getEmail())).thenReturn(Optional.of(faculty));
        when(encoder.matches(dto.getPassword(), faculty.getPasswordHash())).thenReturn(true);
        when(jwtUtil.generateToken(2L, dto.getEmail(), "FACULTY")).thenReturn("faculty.jwt.token");

        JwtResponseDTO response = authService.loginFaculty(dto);

        assertNotNull(response);
        assertEquals("FACULTY", response.getRole());
        assertEquals("faculty.jwt.token", response.getToken());
    }

    

    @Test
    void changePassword_wrongOldPassword_throwsInvalidCredentialsException() {
        Student student = new Student();
        student.setEmail("rahul@college.edu");
        student.setPasswordHash("correct_hash");

        when(studentRepo.findByEmail("rahul@college.edu"))
                .thenReturn(Optional.of(student));
        when(encoder.matches("WrongOldPass@1", "correct_hash")).thenReturn(false);

        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setOldPassword("WrongOldPass@1");
        dto.setNewPassword("NewPass@123");

        assertThrows(InvalidCredentialsException.class,
                () -> authService.changePassword("rahul@college.edu", "STUDENT", dto));
    }
}
