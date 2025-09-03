package com.api.dto.auth.register;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RegisteredUserResponseDto(
  @JsonProperty("userId") String id,
  String email,
  String registrationLink,
  String message,
  String tokenExpiresAt
) {}
