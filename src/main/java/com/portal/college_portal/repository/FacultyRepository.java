package com.portal.college_portal.repository;

import com.portal.college_portal.entity.FacultyPersonal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FacultyRepository extends JpaRepository<FacultyPersonal, Long> {
    Optional<FacultyPersonal> findByEmail(String email);
}
