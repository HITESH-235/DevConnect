package com.devconnect.DevConnect.dto.project;

import tools.jackson.databind.JsonNode;

// A missing property is Java null. An explicit JSON null is a NullNode.
public record PatchProjectRequestDTO(JsonNode title, JsonNode description,
        JsonNode status, JsonNode ownerId, JsonNode skillIds, JsonNode memberIds) {}
