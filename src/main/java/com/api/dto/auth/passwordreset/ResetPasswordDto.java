package com.api.dto.auth.passwordreset;

import com.api.dto.DescribedSceneDto;
import com.api.dto.SceneDto;

import java.util.List;

public record ResetPasswordDto(List<SceneDto> valid, List<DescribedSceneDto> validation, List<SceneDto> expiredResetToken) {}
