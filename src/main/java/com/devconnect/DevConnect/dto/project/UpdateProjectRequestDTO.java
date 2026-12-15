package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import java.util.List;

public record UpdateProjectRequestDTO(String title, String description, ProjectStatus status,
        Long ownerId, List<Long> skillIds, List<Long> memberIds) {}
