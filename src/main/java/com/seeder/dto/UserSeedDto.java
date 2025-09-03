package com.seeder.dto;

public record UserSeedDto(String id,
                          String email,
                          String username,
                          String firstname,
                          String lastname,
                          String password,
                          String roleId,
                          String status) {}
