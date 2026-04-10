package com.portal.college_portal;

import com.portal.college_portal.dto.UpdateProfileDTO;
import com.portal.college_portal.entity.Student;
import com.portal.college_portal.exception.ResourceNotFoundException;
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

class StudentProfileTest {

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
    void getStudentProfile_existingStudent_returnsCorrectName() {
        Student student = new Student();
        student.setId(1L);
        student.setName("Rahul Kumar");
        student.setEmail("rahul@college.edu");
        student.setBranch("CSE");
        student.setSemester(3);
        student.setEnrollmentYear(2024);

        when(studentRepo.findByEmail("rahul@college.edu"))
                .thenReturn(Optional.of(student));

        Object result = authService.getStudentProfile("rahul@college.edu");

        assertNotNull(result);
        @SuppressWarnings("unchecked")
        Map<String, Object> profile = (Map<String, Object>) result;
        assertEquals("Rahul Kumar", profile.get("name"));
    }

    @Test
    void getStudentProfile_existingStudent_returnsCorrectBranch() {
        Student student = new Student();
        student.setId(1L);
        student.setName("Priya Singh");
        student.setEmail("priya@college.edu");
        student.setBranch("ECE");
        student.setSemester(5);

        when(studentRepo.findByEmail("priya@college.edu"))
                .thenReturn(Optional.of(student));

        @SuppressWarnings("unchecked")
        Map<String, Object> profile = (Map<String, Object>)
                authService.getStudentProfile("priya@college.edu");

        assertEquals("ECE", profile.get("branch"));
        assertEquals(5, profile.get("semester"));
    }

    @Test
    void getStudentProfile_existingStudent_returnsEmailField() {
        Student student = new Student();
        student.setId(2L);
        student.setName("Ankit Patel");
        student.setEmail("ankit@college.edu");
        student.setBranch("ME");

        when(studentRepo.findByEmail("ankit@college.edu"))
                .thenReturn(Optional.of(student));

        @SuppressWarnings("unchecked")
        Map<String, Object> profile = (Map<String, Object>)
                authService.getStudentProfile("ankit@college.edu");

        assertEquals("ankit@college.edu", profile.get("email"));
    }

    @Test
    void getStudentProfile_studentNotFound_throwsResourceNotFoundException() {
        when(studentRepo.findByEmail("nobody@college.edu"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> authService.getStudentProfile("nobody@college.edu"));
    }

   

    @Test
    void updateStudentProfile_newPhone_updatesPhoneCorrectly() {
        Student student = new Student();
        student.setEmail("rahul@college.edu");
        student.setPhone("9000000000");

        when(studentRepo.findByEmail("rahul@college.edu"))
                .thenReturn(Optional.of(student));
        when(studentRepo.save(any(Student.class))).thenReturn(student);

        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setPhone("9876543210");

        authService.updateStudentProfile("rahul@college.edu", dto);

        assertEquals("9876543210", student.getPhone());
        verify(studentRepo, times(1)).save(student);
    }

    @Test
    void updateStudentProfile_newAddress_updatesAddressCorrectly() {
        Student student = new Student();
        student.setEmail("rahul@college.edu");
        student.setAddress("Old Address");

        when(studentRepo.findByEmail("rahul@college.edu"))
                .thenReturn(Optional.of(student));
        when(studentRepo.save(any(Student.class))).thenReturn(student);

        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setAddress("123 New Street, Bengaluru");

        authService.updateStudentProfile("rahul@college.edu", dto);

        assertEquals("123 New Street, Bengaluru", student.getAddress());
    }

    @Test
    void updateStudentProfile_nullCityField_doesNotOverwriteExistingCity() {
        Student student = new Student();
        student.setEmail("rahul@college.edu");
        student.setCity("Chennai");
        student.setPhone("9000000000");

        when(studentRepo.findByEmail("rahul@college.edu"))
                .thenReturn(Optional.of(student));
        when(studentRepo.save(any(Student.class))).thenReturn(student);

        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setPhone("9876543210");
        // city is intentionally null — should NOT overwrite "Chennai"

        authService.updateStudentProfile("rahul@college.edu", dto);

        assertEquals("Chennai", student.getCity());
        assertEquals("9876543210", student.getPhone());
    }

    @Test
    void updateStudentProfile_allFields_updatesAllCorrectly() {
        Student student = new Student();
        student.setEmail("rahul@college.edu");

        when(studentRepo.findByEmail("rahul@college.edu"))
                .thenReturn(Optional.of(student));
        when(studentRepo.save(any(Student.class))).thenReturn(student);

        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setPhone("9111111111");
        dto.setAddress("45 MG Road");
        dto.setCity("Bengaluru");
        dto.setPincode("560001");

        authService.updateStudentProfile("rahul@college.edu", dto);

        assertEquals("9111111111", student.getPhone());
        assertEquals("45 MG Road",  student.getAddress());
        assertEquals("Bengaluru",   student.getCity());
        assertEquals("560001",      student.getPincode());
    }

    @Test
    void updateStudentProfile_studentNotFound_throwsResourceNotFoundException() {
        when(studentRepo.findByEmail("ghost@college.edu"))
                .thenReturn(Optional.empty());

        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setPhone("9000000000");

        assertThrows(ResourceNotFoundException.class,
                () -> authService.updateStudentProfile("ghost@college.edu", dto));
    }

    @Test
    void updateStudentProfile_savesOnce() {
        Student student = new Student();
        student.setEmail("rahul@college.edu");

        when(studentRepo.findByEmail("rahul@college.edu"))
                .thenReturn(Optional.of(student));
        when(studentRepo.save(any(Student.class))).thenReturn(student);

        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setPhone("9876543210");

        authService.updateStudentProfile("rahul@college.edu", dto);

        // verify save was called exactly once — not zero, not twice
        verify(studentRepo, times(1)).save(student);
    }
}
