package com.api.dto.auth;

import com.api.dto.SceneDto;

import java.util.List;

public record Rbac(List<SceneDto> admin, List<SceneDto> manager, List<SceneDto> mentor, List<SceneDto> learner) {}
