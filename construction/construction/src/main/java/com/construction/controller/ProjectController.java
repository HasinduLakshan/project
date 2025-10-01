package com.construction.controller;

import com.construction.model.Package;
import com.construction.model.ProjectType;
import com.construction.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @GetMapping("/types")
    public ResponseEntity<List<ProjectType>> getAllProjectTypes() {
        List<ProjectType> projectTypes = projectService.getAllProjectTypes();
        return ResponseEntity.ok(projectTypes);
    }

    @GetMapping("/types/{id}")
    public ResponseEntity<ProjectType> getProjectTypeById(@PathVariable Long id) {
        return projectService.getProjectTypeById(id)
                .map(projectType -> ResponseEntity.ok().body(projectType))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/types/{projectTypeId}/packages")
    public ResponseEntity<List<Package>> getPackagesByProjectType(@PathVariable Long projectTypeId) {
        List<Package> packages = projectService.getPackagesByProjectType(projectTypeId);
        return ResponseEntity.ok(packages);
    }

    @GetMapping("/packages/{id}")
    public ResponseEntity<Package> getPackageById(@PathVariable Long id) {
        return projectService.getPackageById(id)
                .map(pkg -> ResponseEntity.ok().body(pkg))
                .orElse(ResponseEntity.notFound().build());
    }
}