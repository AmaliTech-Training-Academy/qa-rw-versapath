package com.api.dto.auth.register;

import com.api.dto.ExpectedDto;
import com.api.dto.RequestDto;

public record AcceptInviteForChangedUser(String desc,
                                         RegInviteClaimsDto claims,
                                         RequestDto request,
                                         ExpectedDto expected) {}
