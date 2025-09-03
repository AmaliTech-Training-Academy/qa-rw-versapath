package com.api.specs;

import com.util.Envs;
import com.util.allure.AllureTimingFilter;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RequestSpecs {

  public static RequestSpecification defaultSpec() {
    return new RequestSpecBuilder()
      .setBaseUri(Envs.API_BASE_URI)
      .setBasePath("/api/v1")
      .setContentType("application/json")
      .log(LogDetail.ALL)
      .addFilter(new AllureTimingFilter())
      .build();
  }

  public static RequestSpecification withAuthSpec(String token) {
    return new RequestSpecBuilder()
      .addRequestSpecification(defaultSpec())
      .addHeader("Authorization", "Bearer " + token)
      .build();
  }
}
