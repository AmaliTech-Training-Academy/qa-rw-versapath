package com.api.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExpectedDto {
  private int status;
  private String schema;
  private String roleName;
}
