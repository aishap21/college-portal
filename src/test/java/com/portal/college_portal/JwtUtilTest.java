package com.portal.college_portal;

import com.portal.college_portal.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

   
    private static final String TEST_SECRET =
            "CollegePortalSecretKey2024LandmineSoftXYZ123456789";

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secretKey", TEST_SECRET);
    }

   

    @Test
    void generateToken_returnsNonNullNonEmptyToken() {
        String token = jwtUtil.generateToken(1L, "rahul@college.edu", "STUDENT");
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void generateToken_tokenHasThreeParts() {
        // JWT always has 3 parts separated by dots: header.payload.signature
        String token = jwtUtil.generateToken(1L, "rahul@college.edu", "STUDENT");
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length);
    }



    @Test
    void getEmailFromToken_returnsCorrectEmail() {
        String email = "rahul@college.edu";
        String token = jwtUtil.generateToken(1L, email, "STUDENT");
        assertEquals(email, jwtUtil.getEmailFromToken(token));
    }

    @Test
    void getEmailFromToken_facultyEmail_returnsCorrectly() {
        String email = "sharma@college.edu";
        String token = jwtUtil.generateToken(5L, email, "FACULTY");
        assertEquals(email, jwtUtil.getEmailFromToken(token));
    }

    // ── ROLE EXTRACTION ────────────────────────────────────────────────────────

    @Test
    void getRoleFromToken_studentRole_returnsSTUDENT() {
        String token = jwtUtil.generateToken(1L, "rahul@college.edu", "STUDENT");
        assertEquals("STUDENT", jwtUtil.getRoleFromToken(token));
    }

    @Test
    void getRoleFromToken_facultyRole_returnsFACULTY() {
        String token = jwtUtil.generateToken(2L, "prof@college.edu", "FACULTY");
        assertEquals("FACULTY", jwtUtil.getRoleFromToken(token));
    }

    @Test
    void getRoleFromToken_adminRole_returnsAdmin() {
        String token = jwtUtil.generateToken(3L, "admin@college.edu", "Admin");
        assertEquals("Admin", jwtUtil.getRoleFromToken(token));
    }

   

    @Test
    void getUserIdFromToken_returnsCorrectId() {
        String token = jwtUtil.generateToken(42L, "rahul@college.edu", "STUDENT");
        assertEquals(42L, jwtUtil.getUserIdFromToken(token));
    }


    @Test
    void validateToken_freshToken_returnsTrue() {
        String token = jwtUtil.generateToken(1L, "rahul@college.edu", "STUDENT");
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_tamperedToken_returnsFalse() {
        String token = jwtUtil.generateToken(1L, "rahul@college.edu", "STUDENT");
        String tampered = token + "tampered";
        assertFalse(jwtUtil.validateToken(tampered));
    }

    @Test
    void validateToken_randomString_returnsFalse() {
        assertFalse(jwtUtil.validateToken("this.is.not.a.real.token"));
    }

    @Test
    void validateToken_emptyString_returnsFalse() {
        assertFalse(jwtUtil.validateToken(""));
    }
}
