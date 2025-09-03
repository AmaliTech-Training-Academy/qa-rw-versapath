package com.api.endpoint;

import com.api.specs.AuthRequestSpecs;
import com.api.specs.RequestSpecs;
import com.api.specs.ResponseSpecs;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class AuthEndpoint {

  @Step("Register user and send invite")
  public Response inviteUser(String accessToken, Map<String, Object> payload, int status) {
    return given()
      .spec(RequestSpecs.withAuthSpec(accessToken))
      .body(payload)
      .when()
      .post("/register/invite-user")
      .then()
      .spec(ResponseSpecs.defaultSpec(status))
      .extract()
      .response();
  }

  @Step("Complete registration process")
  public Response acceptInvite(String invite, Map<String, Object> payload, int status) {
    return given()
      .spec(RequestSpecs.defaultSpec())
      .queryParam("invite", invite)
      .body(payload)
      .when()
      .patch("/register/complete-registration")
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

  @Step("Request to reset password")
  public Response forgotPassword(String email, int status) {
    return given()
      .spec(AuthRequestSpecs.defaultSpec())
      .body(Map.of("email", email))
      .when()
      .post("/forgot-password")
      .then()
      .spec(ResponseSpecs.defaultSpec(status))
      .extract()
      .response();
  }

  @Step("Reset password")
  public Response resetPassword(String resetToken, Map<String, Object> payload, int status) {
    return given()
      .spec(AuthRequestSpecs.defaultSpec())
      .queryParam("reset", resetToken)
      .body(payload)
      .when()
      .post("/reset-password")
      .then()
      .spec(ResponseSpecs.defaultSpec(status))
      .extract()
      .response();
  }
}
