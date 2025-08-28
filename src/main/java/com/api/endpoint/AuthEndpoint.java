package com.api.endpoint;

import com.api.specs.AuthRequestSpecs;
import com.api.specs.ResponseSpecs;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthEndpoint {

  @Step("Register user and send invite")
  public Response sendInvite(String accessToken, Map<String, Object> payload, int status) {
    return given()
      .spec(AuthRequestSpecs.withAuthSpec(accessToken))
      .body(payload)
      .when()
      .post("/invite")
      .then()
      .spec(ResponseSpecs.defaultSpec(status))
      .extract()
      .response();
  }

  @Step("Complete registration process")
  public Response acceptInvite(String invite, Map<String, Object> payload, int status) {
    return given()
      .spec(AuthRequestSpecs.defaultSpec())
      .queryParam("token", invite)
      .body(payload)
      .when()
      .patch("/complete-registration")
      .then()
      .spec(ResponseSpecs.defaultSpec(status))
      .extract()
      .response();
  }

  @Step("Authenticate user with email & password")
  public Response authenticateUser(Map<String, Object> credentials, int status) {
    return given()
      .spec(AuthRequestSpecs.defaultSpec())
      .body(credentials)
      .when()
      .post("/login")
      .then()
      .spec(ResponseSpecs.defaultSpec(status))
      .extract()
      .response();
  }
}
