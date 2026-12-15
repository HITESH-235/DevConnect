package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import tools.jackson.databind.JsonNode;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public DeveloperServiceImpl(DeveloperRepository developers, SkillRepository skills) {
        this.developers = developers;
        this.skills = skills;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developers.findAll().stream().map(this::response).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long id) {
        return response(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developers.findBySkillName(skill).stream().map(this::response).toList();
    }

    @Override
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request) {
        required(request.name(), request.email(), request.phoneNumber(), request.bio(), request.yearsOfExperience());
        if (developers.existsByEmailOrPhoneNumber(request.email(), request.phoneNumber())
                || request.gitHubUrl() != null && developers.existsByGithubInURL(request.gitHubUrl())
                || request.linkedInUrl() != null && developers.existsByLinkedInURL(request.linkedInUrl())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer contact or URL already exists");
        }
        Developer developer = new Developer();
        apply(developer, request.name(), request.email(), request.phoneNumber(), request.bio(),
                request.city(), request.yearsOfExperience(), request.gitHubUrl(),
                request.linkedInUrl(), request.skillIds());
        return response(developers.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Developer developer = find(id);
        required(request.name(), request.email(), request.phoneNumber(), request.bio(), request.yearsOfExperience());
        conflict(developer, request.email(), request.phoneNumber(), request.gitHubUrl(), request.linkedInUrl());
        apply(developer, request.name(), request.email(), request.phoneNumber(), request.bio(),
                request.city(), request.yearsOfExperience(), request.gitHubUrl(),
                request.linkedInUrl(), request.skillIds());
        return response(developers.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request) {
        Developer developer = find(id);
        String email = string(request.email(), developer.getEmail(), false);
        String phone = string(request.phoneNumber(), developer.getPhoneNumber(), false);
        String github = string(request.gitHubUrl(), developer.getGithubInURL(), true);
        String linkedin = string(request.linkedInUrl(), developer.getLinkedInURL(), true);
        conflict(developer, email, phone, github, linkedin);
        developer.setName(string(request.name(), developer.getName(), false));
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(string(request.bio(), developer.getBio(), false));
        developer.setCity(string(request.city(), developer.getCity(), true));
        developer.setYearsOfExperience(number(request.yearsOfExperience(), developer.getYearsOfExperience()));
        developer.setGithubInURL(github);
        developer.setLinkedInURL(linkedin);
        if (request.skillIds() != null) {
            developer.setSkills(resolveSkills(skillIds(request.skillIds())));
        }
        return response(developers.saveAndFlush(developer));
    }

    private Developer find(Long id) {
        return developers.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private void apply(Developer developer, String name, String email, String phone, String bio,
            String city, Double years, String github, String linkedin, List<Long> skillIds) {
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phone);
        developer.setBio(bio);
        developer.setCity(city);
        developer.setYearsOfExperience(years);
        developer.setGithubInURL(github);
        developer.setLinkedInURL(linkedin);
        developer.setSkills(resolveSkills(skillIds));
    }

    private List<Skill> resolveSkills(List<Long> ids) {
        if (ids == null) return List.of();
        if (ids.stream().anyMatch(Objects::isNull) || ids.stream().distinct().count() != ids.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "skillIds must contain unique IDs");
        List<Skill> found = skills.findAllById(ids);
        if (found.size() != ids.size())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found");
        return found;
    }

    private void conflict(Developer developer, String email, String phone, String github, String linkedin) {
        Long id = developer.getDeveloperId();
        if (developers.existsByEmailAndDeveloperIdNot(email, id)
                || developers.existsByPhoneNumberAndDeveloperIdNot(phone, id)
                || github != null && developers.existsByGithubInURLAndDeveloperIdNot(github, id)
                || linkedin != null && developers.existsByLinkedInURLAndDeveloperIdNot(linkedin, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer contact or URL already exists");
    }

    private void required(String name, String email, String phone, String bio, Double years) {
        if (name == null || name.isBlank() || email == null || email.isBlank()
                || phone == null || phone.isBlank() || bio == null || bio.isBlank()
                || years == null || years < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Required developer fields are missing or invalid");
    }

    private String string(JsonNode node, String current, boolean nullable) {
        if (node == null) return current;
        if (node.isNull()) {
            if (nullable) return null;
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Required field cannot be null");
        }
        if (!node.isTextual() || !nullable && node.asText().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid text field");
        return node.asText();
    }

    private Double number(JsonNode node, Double current) {
        if (node == null) return current;
        if (!node.isNumber() || node.doubleValue() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid yearsOfExperience");
        return node.doubleValue();
    }

    private List<Long> skillIds(JsonNode node) {
        if (!node.isArray()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "skillIds must be an array");
        for (JsonNode item : node)
            if (!item.canConvertToLong()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid skill ID");
        return java.util.stream.StreamSupport.stream(node.spliterator(), false).map(JsonNode::longValue).toList();
    }

    private DeveloperResponseDTO response(Developer d) {
        return new DeveloperResponseDTO(d.getDeveloperId(), d.getName(), d.getEmail(),
                d.getPhoneNumber(), d.getBio(), d.getCity(), d.getYearsOfExperience(),
                d.getGithubInURL(), d.getLinkedInURL(),
                d.getSkills().stream().map(Skill::getName).sorted().toList(),
                d.getCreatedAt(), d.getUpdatedAt());
    }
}
