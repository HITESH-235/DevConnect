package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;
import java.util.List;

public interface ProjectService {
    List<ProjectResponseDTO> list();
    ProjectResponseDTO get(Long id);
    List<ProjectResponseDTO> search(String skill);
    List<ProjectResponseDTO> byDeveloper(Long developerId);
    ProjectResponseDTO create(CreateProjectRequestDTO request);
    ProjectResponseDTO replace(Long id, UpdateProjectRequestDTO request);
    ProjectResponseDTO patch(Long id, PatchProjectRequestDTO request);
}
