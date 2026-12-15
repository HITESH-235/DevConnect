package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;

    public ProjectController(ProjectService service) { this.service = service; }

    @GetMapping
    public List<ProjectResponseDTO> list() { return service.list(); }

    @GetMapping("/{id}")
    public ProjectResponseDTO get(@PathVariable Long id) { return service.get(id); }

    @GetMapping("/search")
    public List<ProjectResponseDTO> search(@RequestParam String skill) { return service.search(skill); }

    @GetMapping("/developer/{developerId}")
    public List<ProjectResponseDTO> byDeveloper(@PathVariable Long developerId) {
        return service.byDeveloper(developerId);
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> create(@RequestBody CreateProjectRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public ProjectResponseDTO replace(@PathVariable Long id, @RequestBody UpdateProjectRequestDTO request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public ProjectResponseDTO patch(@PathVariable Long id, @RequestBody PatchProjectRequestDTO request) {
        return service.patch(id, request);
    }
}
