package com.api.dto.auth.passwordreset;

import com.api.dto.DescribedSceneDto;

import java.util.List;

public record ForgotPasswordDto(List<DescribedSceneDto> valid, List<DescribedSceneDto> validation) {}
