package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;

    public DeveloperController(DeveloperService service) { this.service = service; }

    @GetMapping
    public List<DeveloperResponseDTO> list() { return service.getAllDevelopers(); }

    @GetMapping("/{id}")
    public DeveloperResponseDTO get(@PathVariable Long id) { return service.getDeveloperByID(id); }

    @GetMapping("/search")
    public List<DeveloperResponseDTO> search(@RequestParam String skill) {
        return service.getDevelopersBySkill(skill);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> create(@RequestBody CreateDeveloperRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addDeveloper(request));
    }

    @PutMapping("/{id}")
    public DeveloperResponseDTO replace(@PathVariable Long id, @RequestBody UpdateDeveloperRequestDTO request) {
        return service.replaceDeveloper(id, request);
    }

    @PatchMapping("/{id}")
    public DeveloperResponseDTO patch(@PathVariable Long id, @RequestBody PatchDeveloperRequestDTO request) {
        return service.updateDeveloper(id, request);
    }
}
