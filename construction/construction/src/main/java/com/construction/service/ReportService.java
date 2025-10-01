package com.construction.service;

import com.construction.dto.ReportRequest;
import com.construction.model.*;
import com.construction.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {
    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSelectionRepository userSelectionRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    public Report generateCustomReport(Long generatorId, ReportRequest request) {
        User generator = userRepository.findById(generatorId)
                .orElseThrow(() -> new RuntimeException("Generator not found"));

        User targetUser = null;
        if (request.getUserId() != null) {
            targetUser = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("Target user not found"));
        } else if (generator.getRole() == Role.USER) {
            // For regular users, generate report for themselves
            targetUser = generator;
        }

        // Generate report data based on selected fields
        Map<String, Object> reportData = generateReportData(request, targetUser);

        Report report = new Report();
        report.setGeneratedBy(generator);
        report.setUser(targetUser);
        report.setReportName(request.getReportName());
        report.setReportType(request.getReportType());
        report.setSelectedFields(String.join(",", request.getFields()));

        try {
            report.setReportData(objectMapper.writeValueAsString(reportData));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing report data", e);
        }

        return reportRepository.save(report);
    }

    private Map<String, Object> generateReportData(ReportRequest request, User user) {
        Map<String, Object> reportData = new HashMap<>();

        if (request.getFields() == null || request.getFields().isEmpty()) {
            throw new RuntimeException("No fields selected for the report.");
        }

        if (request.getReportType().equals("USER_SELECTIONS") && user != null) {
            List<UserSelection> selections = userSelectionRepository.findByUserUserId(user.getUserId());
            List<Map<String, Object>> selectionData = new ArrayList<>();

            for (UserSelection selection : selections) {
                Map<String, Object> selectionInfo = new HashMap<>();

                if (request.getFields().contains("projectType") && selection.getProjectType() != null) {
                    selectionInfo.put("projectType", selection.getProjectType().getTypeName());
                }
                if (request.getFields().contains("packageName") && selection.getSelectedPackage() != null) {
                    selectionInfo.put("packageName", selection.getSelectedPackage().getPackageName());
                }
                if (request.getFields().contains("landSize")) {
                    selectionInfo.put("landSize", selection.getLandSize());
                }
                if (request.getFields().contains("calculatedPrice")) {
                    selectionInfo.put("calculatedPrice", selection.getCalculatedPrice());
                }
                if (request.getFields().contains("status")) {
                    selectionInfo.put("status", selection.getStatus());
                }
                if (request.getFields().contains("adminVerified")) {
                    selectionInfo.put("adminVerified", selection.getAdminVerified());
                }
                if (request.getFields().contains("createdAt")) {
                    selectionInfo.put("createdAt", selection.getCreatedAt());
                }
                selectionData.add(selectionInfo);
            }
            reportData.put("selections", selectionData);
        }

        return reportData;
    }

    public void deleteReport(Long reportId) {
        if (!reportRepository.existsById(reportId)) {
            throw new RuntimeException("Report not found");
        }
        reportRepository.deleteById(reportId);
    }

    public Optional<Report> getReportById(Long reportId) {
        return reportRepository.findById(reportId);
    }

    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }

    public List<Report> getUserReports(Long userId) {
        return reportRepository.findByUserUserId(userId);
    }

    // New method for admin reports
    public List<Report> getReportsByGeneratorId(Long generatorId) {
        return reportRepository.findByGeneratedByUserId(generatorId);
    }

    // Method to get all reports generated by admins
    public List<Report> getAllAdminReports() {
        return reportRepository.findAll().stream()
                .filter(report -> report.getGeneratedBy() != null &&
                        report.getGeneratedBy().getRole() == Role.ADMIN)
                .collect(Collectors.toList());
    }
}