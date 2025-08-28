package com.e2e.dto.auth;

import com.e2e.dto.SceneDto;

import java.util.List;

public record LoginDto(List<SceneDto> fail, List<SceneDto> success) {}
