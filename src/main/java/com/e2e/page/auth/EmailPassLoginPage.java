package com.e2e.page.auth;

import com.e2e.page.BasePage;

import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;

public class EmailPassLoginPage extends BasePage {
  @Step("Enter email: {email}")
  public void enterEmail(String email) {
    $("#email").sendKeys(email);
  }

  @Step("Enter password: {password}")
  public void enterPassword(String password) {
    $("#password").sendKeys(password);
  }

  public boolean hasErrorMessage(String message) {
    return waitForElementWithText("h3[data-test='error']", message);
  }

  @Step("Click `Login` button")
  private void clickLogin() {
    $("#login-button").click();
  }

  public BasePage login(String email, String password) {
    enterEmail(email);
    enterPassword(password);
    clickLogin();

    return this;
  }

  @Override
  protected void prepareIsLoadedCheckpoints() {
    waitWithin(() ->
        $("#login-button").isEnabled() &&
          $("#email").isDisplayed() &&
          $("#password").isDisplayed(),
      5
    );
  }
}
