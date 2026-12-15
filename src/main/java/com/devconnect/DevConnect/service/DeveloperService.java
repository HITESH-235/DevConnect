package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;

import java.util.List;
import java.util.Map;

public interface DeveloperService {

    /*
    Returns all the developers present in the Developer Store
     */
    public List<Developer> getAllDevelopers();

    public DeveloperResponseDTO getDeveloperByID(Long developerId);

    public List<Developer> getDevelopersBySkill(String skill);

    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    public Developer replaceDeveloper(Long developerId, Developer newDeveloper);

    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues);

}
