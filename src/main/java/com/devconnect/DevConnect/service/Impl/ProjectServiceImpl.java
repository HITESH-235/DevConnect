package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.service.ProjectService;
import tools.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projects;
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public ProjectServiceImpl(ProjectRepository projects, DeveloperRepository developers, SkillRepository skills) {
        this.projects = projects;
        this.developers = developers;
        this.skills = skills;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> list() { return projects.findAll().stream().map(this::response).toList(); }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO get(Long id) { return response(find(id)); }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> search(String skill) {
        return projects.findBySkillName(skill).stream().map(this::response).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> byDeveloper(Long developerId) {
        developer(developerId);
        return projects.findByDeveloperId(developerId).stream().map(this::response).toList();
    }

    @Override
    public ProjectResponseDTO create(CreateProjectRequestDTO request) {
        required(request.title(), request.description(), request.status(), request.ownerId());
        Project project = new Project();
        apply(project, request.title(), request.description(), request.status(),
                request.ownerId(), request.skillIds(), request.memberIds());
        return response(projects.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO replace(Long id, UpdateProjectRequestDTO request) {
        Project project = find(id);
        required(request.title(), request.description(), request.status(), request.ownerId());
        apply(project, request.title(), request.description(), request.status(),
                request.ownerId(), request.skillIds(), request.memberIds());
        return response(projects.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO patch(Long id, PatchProjectRequestDTO request) {
        Project project = find(id);
        project.setTitle(string(request.title(), project.getTitle()));
        project.setDescription(string(request.description(), project.getDescription()));
        if (request.status() != null) project.setStatus(status(request.status()));
        if (request.ownerId() != null) project.setOwner(developer(longId(request.ownerId())));
        if (request.skillIds() != null) project.setSkills(resolveSkills(ids(request.skillIds())));
        if (request.memberIds() != null) setMembers(project, ids(request.memberIds()));
        if (project.getMembers().stream().anyMatch(member ->
                member.getDeveloper().getDeveloperId().equals(project.getOwner().getDeveloperId())))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Owner cannot also be a member");
        return response(projects.saveAndFlush(project));
    }

    private Project find(Long id) {
        return projects.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private Developer developer(Long id) {
        return developers.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private void apply(Project project, String title, String description, ProjectStatus status,
            Long ownerId, List<Long> skillIds, List<Long> memberIds) {
        project.setTitle(title);
        project.setDescription(description);
        project.setStatus(status);
        project.setOwner(developer(ownerId));
        project.setSkills(resolveSkills(skillIds));
        setMembers(project, memberIds);
    }

    private List<Skill> resolveSkills(List<Long> ids) {
        if (ids == null) return List.of();
        unique(ids);
        List<Skill> found = skills.findAllById(ids);
        if (found.size() != ids.size())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found");
        return found;
    }

    private void setMembers(Project project, List<Long> ids) {
        List<Long> wantedIds = ids == null ? List.of() : ids;
        unique(wantedIds);
        List<Developer> found = developers.findAllById(wantedIds);
        if (found.size() != wantedIds.size())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        if (wantedIds.contains(project.getOwner().getDeveloperId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Owner cannot also be a member");
        List<ProjectMember> members = project.getMembers();
        members.removeIf(member -> !wantedIds.contains(member.getDeveloper().getDeveloperId()));
        for (Developer developer : found) {
            boolean alreadyMember = members.stream().anyMatch(member ->
                    member.getDeveloper().getDeveloperId().equals(developer.getDeveloperId()));
            if (!alreadyMember) {
                ProjectMember member = new ProjectMember();
                member.setProject(project);
                member.setDeveloper(developer);
                member.setMemberRole(MemberRole.CONTRIBUTOR);
                members.add(member);
            }
        }
    }

    private void unique(List<Long> ids) {
        if (ids.stream().anyMatch(Objects::isNull) || ids.stream().distinct().count() != ids.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "IDs must be unique and non-null");
    }

    private void required(String title, String description, ProjectStatus status, Long ownerId) {
        if (title == null || title.isBlank() || description == null || description.isBlank()
                || status == null || ownerId == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Required project fields are missing");
    }

    private String string(JsonNode node, String current) {
        if (node == null) return current;
        if (!node.isTextual() || node.asText().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid text field");
        return node.asText();
    }

    private Long longId(JsonNode node) {
        if (!node.canConvertToLong() || node.longValue() <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ID");
        return node.longValue();
    }

    private List<Long> ids(JsonNode node) {
        if (!node.isArray()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "IDs must be an array");
        List<Long> result = new ArrayList<>();
        for (JsonNode item : node) result.add(longId(item));
        return result;
    }

    private ProjectStatus status(JsonNode node) {
        if (!node.isTextual()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        try { return ProjectStatus.valueOf(node.asText()); }
        catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
    }

    private ProjectResponseDTO response(Project p) {
        return new ProjectResponseDTO(p.getProjectId(), p.getTitle(), p.getDescription(),
                p.getStatus(), p.getOwner().getDeveloperId(),
                p.getMembers().stream().map(m -> m.getDeveloper().getDeveloperId()).toList(),
                p.getSkills().stream().map(Skill::getName).sorted().toList(),
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
