package com.construction.controller;

import com.construction.dto.*;
import com.construction.model.*;
import com.construction.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/user")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class UserController {
    @Autowired
    private UserSelectionService userSelectionService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private UserService userService;

    @PostMapping("/selections")
    public ResponseEntity<?> createUserSelection(@Valid @RequestBody UserSelectionRequest request,
                                                 Authentication authentication) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            UserSelection userSelection = userSelectionService.createUserSelection(userPrincipal.getId(), request);
            return ResponseEntity.ok(userSelection);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @GetMapping("/reports")
    public ResponseEntity<?> getUserReports(Authentication authentication) { // Corrected here
        try {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            List<Report> userReports = reportService.getUserReports(userPrincipal.getId());
            return ResponseEntity.ok(userReports);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @PostMapping("/reports/generate")
    public ResponseEntity<?> generateReport(@Valid @RequestBody ReportRequest request,
                                            Authentication authentication) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            Report generatedReport = reportService.generateCustomReport(userPrincipal.getId(), request);
            return ResponseEntity.ok(generatedReport);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @DeleteMapping("/reports/{id}")
    public ResponseEntity<?> deleteReport(@PathVariable Long id, Authentication authentication) {
        try {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            // Verify the report belongs to the user
            Report report = reportService.getReportById(id)
                    .orElseThrow(() -> new RuntimeException("Report not found"));

            if (!report.getUser().getUserId().equals(userPrincipal.getId())) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Error: You can only delete your own reports"));
            }

            reportService.deleteReport(id);
            return ResponseEntity.ok(new MessageResponse("Report deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<User> getUserProfile(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userService.getUserById(userPrincipal.getId())
                .map(user -> {
                    // Don't return password
                    user.setPassword(null);
                    return ResponseEntity.ok().body(user);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}