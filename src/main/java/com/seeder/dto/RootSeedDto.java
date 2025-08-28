package com.seeder.dto;

import java.util.List;

public record RootSeedDto(List<UserSeedDto> users, List<RoleSeedDto> roles) {}
