package com.api.dto;

import com.api.dto.auth.LoginDto;
import com.api.dto.auth.Rbac;
import com.api.dto.auth.passwordreset.PasswordResetDto;
import com.api.dto.auth.register.RegistrationDto;

public record RootDto(RegistrationDto registration, Rbac rbac, LoginDto login, PasswordResetDto passwordReset) {}
