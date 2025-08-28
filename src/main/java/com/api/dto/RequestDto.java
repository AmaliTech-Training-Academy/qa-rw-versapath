package com.api.dto;

import com.api.dto.auth.register.RegInviteClaimsDto;

import lombok.Builder;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Data
@Builder
public class RequestDto {
  private String roleId;
  private String roleName;

  // User info
  private String fullName;

  // Login credentials payload
  private String email;
  private String password;
  private String confirmPassword;

  public Map<String, Object> credentials() {
    return refinePayload(Map.of(
      "email", getEmail(),
      "password", getPassword()
    ));
  }

  public Map<String, Object> acceptInvite() {
    return refinePayload(Map.of(
      "fullName", getFullName(),
      "password", getPassword(),
      "confirmPassword", getConfirmPassword()
    ));
  }

  public Map<String, Object> sendInvite() {
    return refinePayload(Map.of(
      "email", getEmail(),
      "roleId", getRoleId()
    ));
  }

  public Map<String, Object> resetPass() {
    return refinePayload(Map.of(
      "newPassword", getPassword(),
      "confirmPassword", getConfirmPassword()
    ));
  }

  public RegInviteClaimsDto inviteClaims(String id) {
    return new RegInviteClaimsDto(id, getEmail(), getRoleId());
  }

  private Map<String, Object> refinePayload(Map<String, Object> payload) {
    Map<String, Object> refined = new HashMap<>(payload);
    refined.values().removeIf(Objects::isNull);
    return refined;
  }
}
