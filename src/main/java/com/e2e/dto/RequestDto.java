package com.e2e.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public final class RequestDto {
  private String email;
  private String password;
  private String firstName;
  private String lastName;
  private String roleName;
  private String roleId;
}
