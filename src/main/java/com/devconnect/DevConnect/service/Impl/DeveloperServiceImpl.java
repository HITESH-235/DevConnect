package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }


    @Override
    @Transactional
    public List<Developer> getAllDevelopers() {
        List<Developer> allDevelopers = developerRepository.findAll();

        for(Developer developer : allDevelopers) {
            System.out.println(developer.getSkills());
        }

        return allDevelopers;

    }

    @Override
    @Transactional
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        try {
            Developer developer = developerRepository.getReferenceById(developerId);

            System.out.println(developer.getSkills().size());

            return DeveloperResponseDTO.from(developer);
        } catch (EntityNotFoundException e) {
            e.printStackTrace();

            return null;
        }
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        List<Developer> developersWithSkill = developerRepository.findDevelopersBySkill(skill);

        return developersWithSkill;
    }

    @Override
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        //Duplicate Check
        if(developerRepository.findByEmailOrPhoneNumber(requestDTO.getEmail(),
                requestDTO.getPhoneNumber()).isPresent() ) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName());
        newDeveloper.setEmail(requestDTO.getEmail());
        newDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        newDeveloper.setBio(requestDTO.getBio());
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());


        Developer savedDeveloper = developerRepository.save(newDeveloper);

        return DeveloperResponseDTO.from(savedDeveloper);

    }

    @Override
    public Developer replaceDeveloper(Long developerId, Developer newDeveloper) {
        return null;
    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        return null;
    }
}
