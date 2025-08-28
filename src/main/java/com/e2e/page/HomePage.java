package com.e2e.page;

import com.e2e.page.auth.EmailPassLoginPage;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;

public class HomePage extends BasePage {

  @Step("Go to /login")
  public EmailPassLoginPage navigateToLogin() {
    $("button").shouldHave(text("Login")).click();
    return new EmailPassLoginPage();
  }

  @Override
  protected void prepareIsLoadedCheckpoints() {
    waitWithin(() -> hasElementWithText("button", "Login"), 10);
  }
}
