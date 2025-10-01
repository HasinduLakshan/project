package com.construction.service;

import com.construction.model.Package;
import com.construction.model.ProjectType;
import com.construction.repository.PackageRepository;
import com.construction.repository.ProjectTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {

    @Autowired
    private ProjectTypeRepository projectTypeRepository;

    @Autowired
    private PackageRepository packageRepository;

    public List<ProjectType> getAllProjectTypes() {
        return projectTypeRepository.findAll();
    }

    public Optional<ProjectType> getProjectTypeById(Long id) {
        return projectTypeRepository.findById(id);
    }

    public List<Package> getPackagesByProjectType(Long projectTypeId) {
        return packageRepository.findByProjectTypeProjectTypeId(projectTypeId);
    }

    public Optional<Package> getPackageById(Long id) {
        return packageRepository.findById(id);
    }

    @Transactional
    public ProjectType createProjectType(ProjectType projectType) {
        // Check if project type with same name already exists
        List<ProjectType> existing = projectTypeRepository.findAll();
        boolean nameExists = existing.stream()
                .anyMatch(pt -> pt.getTypeName().equalsIgnoreCase(projectType.getTypeName()));

        if (nameExists) {
            throw new RuntimeException("Project type with this name already exists");
        }

        return projectTypeRepository.save(projectType);
    }

    @Transactional
    public void deleteProjectType(Long id) {
        if (!projectTypeRepository.existsById(id)) {
            throw new RuntimeException("Project type not found");
        }

        // Check if there are packages associated with this project type
        List<Package> associatedPackages = packageRepository.findByProjectTypeProjectTypeId(id);
        if (!associatedPackages.isEmpty()) {
            throw new RuntimeException("Cannot delete project type. There are " + associatedPackages.size() + " packages associated with it. Please delete the packages first.");
        }

        projectTypeRepository.deleteById(id);
    }

    @Transactional
    public Package createPackage(Package packageEntity) {
        // Validate that max land size is greater than min land size
        if (packageEntity.getMaxLandSize().compareTo(packageEntity.getMinLandSize()) <= 0) {
            throw new RuntimeException("Maximum land size must be greater than minimum land size");
        }

        // Check if package with same name already exists for this project type
        List<Package> existingPackages = packageRepository.findByProjectTypeProjectTypeId(
                packageEntity.getProjectType().getProjectTypeId());
        boolean nameExists = existingPackages.stream()
                .anyMatch(pkg -> pkg.getPackageName().equalsIgnoreCase(packageEntity.getPackageName()));

        if (nameExists) {
            throw new RuntimeException("Package with this name already exists for this project type");
        }

        return packageRepository.save(packageEntity);
    }

    @Transactional
    public void deletePackage(Long id) {
        if (!packageRepository.existsById(id)) {
            throw new RuntimeException("Package not found");
        }
        packageRepository.deleteById(id);
    }

    // Additional utility methods
    public long getTotalProjectTypes() {
        return projectTypeRepository.count();
    }

    public long getTotalPackages() {
        return packageRepository.count();
    }

    public List<Package> getAllPackages() {
        return packageRepository.findAll();
    }
}