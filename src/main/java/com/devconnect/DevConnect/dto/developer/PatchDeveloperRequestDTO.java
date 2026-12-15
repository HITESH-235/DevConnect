package com.devconnect.DevConnect.dto.developer;

import tools.jackson.databind.JsonNode;

// A missing property is Java null. An explicit JSON null is a NullNode.
public record PatchDeveloperRequestDTO(JsonNode name, JsonNode email,
        JsonNode phoneNumber, JsonNode bio, JsonNode city,
        JsonNode yearsOfExperience, JsonNode gitHubUrl,
        JsonNode linkedInUrl, JsonNode skillIds) {}
