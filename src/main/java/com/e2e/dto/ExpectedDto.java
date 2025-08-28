package com.e2e.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public final class ExpectedDto {
  private String message;
}
