package com.api.endpoint;

import com.api.specs.RequestSpecs;
import com.api.specs.ResponseSpecs;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class UserEndpoint {

  public Response getUsers(String accessToken, Map<String, Object> params, int status) {
    return given()
      .spec(RequestSpecs.withAuthSpec(accessToken))
      .params(params)
      .when()
      .get("/users")
      .then()
      .spec(ResponseSpecs.defaultSpec(status))
      .extract()
      .response();
  }
}
