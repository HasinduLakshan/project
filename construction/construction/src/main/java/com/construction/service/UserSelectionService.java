package com.construction.service;

import com.construction.dto.UserSelectionRequest;
import com.construction.model.Package;
import com.construction.model.ProjectType;
import com.construction.model.User;
import com.construction.model.UserSelection;
import com.construction.repository.PackageRepository;
import com.construction.repository.ProjectTypeRepository;
import com.construction.repository.UserSelectionRepository;
import com.construction.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserSelectionService {

    @Autowired
    private UserSelectionRepository userSelectionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectTypeRepository projectTypeRepository;

    @Autowired
    private PackageRepository packageRepository;

    public Optional<UserSelection> getSelectionById(Long id) {
        return userSelectionRepository.findById(id);
    }

    @Transactional
    public UserSelection createUserSelection(Long userId, UserSelectionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ProjectType projectType = projectTypeRepository.findById(request.getProjectTypeId())
                .orElseThrow(() -> new RuntimeException("Project type not found"));

        Package selectedPackage = packageRepository.findById(request.getPackageId())
                .orElseThrow(() -> new RuntimeException("Package not found"));

        // Calculate price based on package and land size
        BigDecimal calculatedPrice = selectedPackage.getBasePrice()
                .add(selectedPackage.getPricePerSqft().multiply(request.getLandSize()));

        UserSelection userSelection = new UserSelection();
        userSelection.setUser(user);
        userSelection.setProjectType(projectType);
        userSelection.setSelectedPackage(selectedPackage);
        userSelection.setLandSize(request.getLandSize());
        userSelection.setTimelineDays(selectedPackage.getTimelineDays());
        userSelection.setCalculatedPrice(calculatedPrice);
        userSelection.setUserNotice(request.getUserNotice());

        return userSelectionRepository.save(userSelection);
    }

    public List<UserSelection> getUserSelections(Long userId) {
        return userSelectionRepository.findByUserUserId(userId);
    }

    public List<UserSelection> getAllPendingSelections() {
        return userSelectionRepository.findByAdminVerified(false);
    }

    @Transactional
    public UserSelection verifySelection(Long selectionId, Long adminId) {
        UserSelection selection = userSelectionRepository.findById(selectionId)
                .orElseThrow(() -> new RuntimeException("Selection not found"));

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        selection.setAdminVerified(true);
        selection.setVerifiedBy(admin);
        selection.setVerifiedAt(LocalDateTime.now());
        selection.setStatus("VERIFIED");

        return userSelectionRepository.save(selection);
    }

    @Transactional
    public void deleteUserSelection(Long selectionId) {
        userSelectionRepository.deleteById(selectionId);
    }
}