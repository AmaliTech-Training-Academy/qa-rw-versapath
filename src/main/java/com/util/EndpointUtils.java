package com.util;

import com.api.dto.ExpectedDto;
import com.api.dto.RequestDto;
import com.api.dto.auth.register.RegInviteClaimsDto;
import com.api.dto.users.UserResponseDto;
import com.api.endpoint.AuthEndpoint;
import com.api.endpoint.UserEndpoint;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EndpointUtils {

  public static List<UserResponseDto> getAllUsers(Map<String, Object> params) {
    UserEndpoint userEndpoint = new UserEndpoint();
    return userEndpoint.getUsers(JwtUtils.generateValidAccessToken("admin"), params, 200)
      .then()
      .body(matchesJsonSchemaInClasspath("api/schemas/users/userList.json"))
      .extract()
      .jsonPath()
      .getList("data.users", UserResponseDto.class);
  }

  public static String registerUserAndGetId(String accessToken, RequestDto request, ExpectedDto expected) {
    AuthEndpoint authEndpoint = new AuthEndpoint();
    return authEndpoint.sendInvite(accessToken, request.sendInvite(), expected.getStatus())
      .then()
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
      .extract()
      .jsonPath()
      .getString("id");
  }

  public static String registerUserAndGetInvite(RequestDto request) {
    String id = registerUserAndGetId(
      JwtUtils.generateValidAccessToken("admin"),
      request,
      ExpectedDto.builder()
        .schema("api/schemas/auth/registration/registered.json")
        .status(201)
        .build()
      );
    return JwtUtils.generateValidRegInvite(
      new RegInviteClaimsDto(id, request.getEmail(), request.getRoleId())
    );
  }
}
