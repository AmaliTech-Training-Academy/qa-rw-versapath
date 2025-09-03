package com.api.dto;

import com.api.dto.auth.register.RegInviteClaimsDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Slf4j
public class RequestDto {
  private String roleId;
  private String roleName;

  // User info
  private String id;
  private String username;
  private String firstname;
  private String lastname;

  // Login credentials payload
  private String email;
  private String password;
  private String confirmPassword;

  public Map<String, Object> credentials() {
    return buildPayload(
      List.of(
        entry("email", getEmail()),
        entry("password", getPassword())
      ));
  }

  public Map<String, Object> acceptInvite() {
    return buildPayload(
      List.of(
        entry("username", getUsername()),
        entry("firstName", getFirstname()),
        entry("lastName", getLastname()),
        entry("password", getPassword()),
        entry("confirmPassword", getConfirmPassword())
      ));
  }

  public Map<String, Object> sendInvite() {
    return buildPayload(
      List.of(
        entry("email", getEmail()),
        entry("roleId", getRoleId())
      ));
  }

  public Map<String, Object> resetPass() {
    return buildPayload(
      List.of(
        entry("newPassword", getPassword()),
        entry("confirmPassword", getConfirmPassword())
      ));
  }

  public RegInviteClaimsDto inviteClaims(String id) {
    return new RegInviteClaimsDto(id, getEmail());
  }

  private List<Object> entry(String key, Object value) {
    return Arrays.asList(key, value);
  }

  private Map<String, Object> buildPayload(List<List<Object>> entries) {
    return entries.stream()
      .filter(e -> Objects.nonNull(e.get(1)))
      .collect(Collectors.toMap(
        e -> (String) e.get(0),
        e -> e.get(1))
      );
  }
}
