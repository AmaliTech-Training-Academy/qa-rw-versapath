package com.api.dto.auth.register;

import java.util.Map;

public record RegInviteClaimsDto(String id, String email) {
  public Map<String, String> others() {
    return Map.of("email", email());
  }
}
