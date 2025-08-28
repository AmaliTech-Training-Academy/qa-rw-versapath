package com.api.dto.auth.register;

import com.api.dto.DescribedSceneDto;
import com.api.dto.SceneDto;

import java.util.List;

public record RegistrationDto(List<SceneDto> sendInvite,
                              List<DescribedSceneDto> acceptInvite,
                              List<AcceptInviteForChangedUser> acceptInviteForChangedUser,
                              List<DescribedSceneDto> validateSendInvite,
                              List<DescribedSceneDto> validateAcceptInvite,
                              SceneDto validateExpiredInvite) {}
