package com.api.dto.auth.passwordreset;

public record PasswordResetDto(ForgotPasswordDto forgot, ResetPasswordDto reset) {}
