package com.api.dto.auth;

import com.api.dto.DescribedSceneDto;

import java.util.List;

public record LoginDto(List<DescribedSceneDto> valid, List<DescribedSceneDto> invalid) {}
