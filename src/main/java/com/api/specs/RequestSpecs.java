package com.api.specs;

import com.util.TimeUtils;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.Cookie;
import io.restassured.specification.RequestSpecification;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RequestSpecs {

  public static RequestSpecification defaultSpec() {
    return new RequestSpecBuilder()
      .setContentType("application/json")
      .log(LogDetail.ALL)
      .build();
  }

  public static RequestSpecification withAuthSpec(String token) {
    Cookie signedCookie = new Cookie.Builder("token", token)
      .setPath("/")
      .setSecured(true)
      .setHttpOnly(true)
      .setExpiryDate(TimeUtils.next15Min())
      .build();

    return new RequestSpecBuilder()
      .addRequestSpecification(defaultSpec())
      .addCookie(signedCookie)
      .build();
  }
}
