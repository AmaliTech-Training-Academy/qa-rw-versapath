package com.api.dto.auth;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public record AuthClaimsDto(String id, String email, String name, String roleName) {
  public Map<String, Object> otherClaims() {
    Map<String, Object> payload = new HashMap<>();

    if (Objects.nonNull(email())) payload.put("email", email());
    if (Objects.nonNull(name())) payload.put("fullName", name());
    if (Objects.nonNull(roleName())) payload.put("role", roleName());

    return payload;
  }
}

