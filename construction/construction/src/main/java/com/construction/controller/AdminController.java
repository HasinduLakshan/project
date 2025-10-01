package com.construction.controller;

import com.construction.dto.*;
import com.construction.model.*;
import com.construction.model.Package;
import com.construction.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    @Autowired
    private UserSelectionService userSelectionService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @GetMapping("/selections/pending")
    public ResponseEntity<List<UserSelection>> getPendingSelections() {
        try {
            List<UserSelection> pendingSelections = userSelectionService.getAllPendingSelections();
            return ResponseEntity.ok(pendingSelections);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/selections/{id}/verify")
    public ResponseEntity<?> verifySelection(@PathVariable Long id, Authentication authentication) {
        try {
            UserPrincipal adminPrincipal = (UserPrincipal) authentication.getPrincipal();
            UserSelection verifiedSelection = userSelectionService.verifySelection(id, adminPrincipal.getId());
            return ResponseEntity.ok(verifiedSelection);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @PostMapping("/reports/generate")
    public ResponseEntity<?> generateReport(@Valid @RequestBody ReportRequest request,
                                            Authentication authentication) {
        try {
            UserPrincipal adminPrincipal = (UserPrincipal) authentication.getPrincipal();
            Report generatedReport = reportService.generateCustomReport(adminPrincipal.getId(), request);
            return ResponseEntity.ok(generatedReport);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @GetMapping("/reports")
    public ResponseEntity<?> getAllAdminReports(Authentication authentication) {
        try {
            UserPrincipal adminPrincipal = (UserPrincipal) authentication.getPrincipal();
            List<Report> reports = reportService.getReportsByGeneratorId(adminPrincipal.getId());
            return ResponseEntity.ok(reports);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @GetMapping("/reports/{id}")
    public ResponseEntity<?> getReportById(@PathVariable Long id, Authentication authentication) {
        try {
            UserPrincipal adminPrincipal = (UserPrincipal) authentication.getPrincipal();
            Report report = reportService.getReportById(id)
                    .orElseThrow(() -> new RuntimeException("Report not found"));

            if (!report.getGeneratedBy().getUserId().equals(adminPrincipal.getId())) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Error: You can only access reports you generated"));
            }

            return ResponseEntity.ok(report);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @DeleteMapping("/reports/{id}")
    public ResponseEntity<?> deleteReport(@PathVariable Long id, Authentication authentication) {
        try {
            UserPrincipal adminPrincipal = (UserPrincipal) authentication.getPrincipal();
            Report report = reportService.getReportById(id)
                    .orElseThrow(() -> new RuntimeException("Report not found"));

            if (!report.getGeneratedBy().getUserId().equals(adminPrincipal.getId())) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Error: You can only delete reports you generated"));
            }

            reportService.deleteReport(id);
            return ResponseEntity.ok(new MessageResponse("Report deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            users.forEach(user -> user.setPassword(null));
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Failed to load users"));
        }
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            return userService.getUserById(id)
                    .map(user -> {
                        user.setPassword(null);
                        return ResponseEntity.ok().body(user);
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Failed to load user"));
        }
    }

    @GetMapping("/users/{id}/selections")
    public ResponseEntity<?> getUserSelections(@PathVariable Long id) {
        try {
            List<UserSelection> selections = userSelectionService.getUserSelections(id);
            return ResponseEntity.ok(selections);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Failed to load user selections"));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats() {
        try {
            List<UserSelection> pendingSelections = userSelectionService.getAllPendingSelections();
            List<User> allUsers = userService.getAllUsers();
            List<Report> allReports = reportService.getAllAdminReports();

            Map<String, Object> stats = new HashMap<>();
            stats.put("pendingSelections", pendingSelections.size());
            stats.put("totalUsers", allUsers.size());
            stats.put("totalReports", allReports.size());

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Failed to load statistics"));
        }
    }

    // NEW PROJECT MANAGEMENT ENDPOINTS
    @PostMapping("/project-types")
    public ResponseEntity<?> createProjectType(@Valid @RequestBody ProjectTypeRequest request) {
        try {
            ProjectType projectType = new ProjectType();
            projectType.setTypeName(request.getTypeName());
            projectType.setDescription(request.getDescription());
            projectType.setBasePrice(request.getBasePrice());

            ProjectType saved = projectService.createProjectType(projectType);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @DeleteMapping("/project-types/{id}")
    public ResponseEntity<?> deleteProjectType(@PathVariable Long id) {
        try {
            projectService.deleteProjectType(id);
            return ResponseEntity.ok(new MessageResponse("Project type deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @PostMapping("/packages")
    public ResponseEntity<?> createPackage(@Valid @RequestBody PackageRequest request) {
        try {
            Package pkg = new Package();
            ProjectType projectType = projectService.getProjectTypeById(request.getProjectTypeId())
                    .orElseThrow(() -> new RuntimeException("Project type not found"));

            pkg.setProjectType(projectType);
            pkg.setPackageName(request.getPackageName());
            pkg.setDescription(request.getDescription());
            pkg.setMinLandSize(request.getMinLandSize());
            pkg.setMaxLandSize(request.getMaxLandSize());
            pkg.setTimelineDays(request.getTimelineDays());
            pkg.setBasePrice(request.getBasePrice());
            pkg.setPricePerSqft(request.getPricePerSqft());

            Package saved = projectService.createPackage(pkg);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    @DeleteMapping("/packages/{id}")
    public ResponseEntity<?> deletePackage(@PathVariable Long id) {
        try {
            projectService.deletePackage(id);
            return ResponseEntity.ok(new MessageResponse("Package deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }
}