package com.util.allure;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class AllureTimingFilter implements Filter {

  @Override
  public Response filter(FilterableRequestSpecification requestSpec,
                         FilterableResponseSpecification responseSpec,
                         FilterContext ctx) {

    long start = System.currentTimeMillis();
    Response response = ctx.next(requestSpec, responseSpec);
    long duration = System.currentTimeMillis() - start;

    // Attach to Allure
    Allure.addAttachment("API Response Time", duration + " ms");
    return response;
  }
}
