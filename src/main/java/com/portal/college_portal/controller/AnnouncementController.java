package com.portal.college_portal.controller;

import com.portal.college_portal.entity.Admin;
import com.portal.college_portal.entity.Announcement;
import com.portal.college_portal.exception.ResourceNotFoundException;
import com.portal.college_portal.repository.AdminRepository;
import com.portal.college_portal.repository.AnnouncementRepository;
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
@RequestMapping("/api/announcements")
@Tag(name = "Announcements", description = "Admin posts announcements. Students and Faculty view them.")
@SecurityRequirement(name = "bearerAuth")
public class AnnouncementController {

    @Autowired private AnnouncementRepository announcementRepo;
    @Autowired private AdminRepository adminRepo;

    @Operation(
        summary = "Create an announcement (Admin only)",
        description = "Admin creates a notice for STUDENT, FACULTY, or ALL. " +
                      "Body: { title, description, targetAudience: STUDENT/FACULTY/ALL, expiresAt: YYYY-MM-DD }"
    )
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Announcement announcement,
                                    Authentication auth) {
        String email = auth.getName();
        Admin admin = adminRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));
        announcement.setCreatedBy(admin);
        announcementRepo.save(announcement);
        return ResponseEntity.ok(Map.of("message", "Announcement created", "id", announcement.getId()));
    }

    @Operation(
        summary = "View announcements",
        description = "Get all announcements. Optionally filter by audience: ?audience=STUDENT or ?audience=FACULTY. " +
                      "ALL announcements are shown to everyone."
    )
    @GetMapping
    public ResponseEntity<List<Announcement>> getAnnouncements(
            @RequestParam(required = false) String audience) {
        List<Announcement> all = announcementRepo.findAll();
        if (audience != null) {
            return ResponseEntity.ok(all.stream()
                    .filter(a -> a.getTargetAudience().equals(audience)
                            || a.getTargetAudience().equals("ALL"))
                    .toList());
        }
        return ResponseEntity.ok(all);
    }
}
