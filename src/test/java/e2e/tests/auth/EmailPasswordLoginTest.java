package e2e.tests.auth;

import com.e2e.dto.ExpectedDto;
import com.e2e.dto.RequestDto;
import com.e2e.page.auth.EmailPassLoginPage;
import e2e.providers.AuthDataProvider;
import e2e.tests.BaseTest;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.testng.Tag;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

public class EmailPasswordLoginTest extends BaseTest {

  private EmailPassLoginPage emailPassLoginPage;

  @BeforeMethod
  public void initialize() {
    emailPassLoginPage = new EmailPassLoginPage();
  }

  @Test(dataProvider = "login-success", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.BLOCKER)
  @Tag("Login")
  @Description("Verify login with valid credentials: {desc}")
  public void verifyLoginWithValidCredentials(String desc, RequestDto request, ExpectedDto expected) {
    assertTrue(emailPassLoginPage.isLoaded());
    emailPassLoginPage.login(request.getEmail(), request.getPassword());
  }

  @Test(dataProvider = "login-fail", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.CRITICAL)
  @Tag("Login")
  @Description("Verify login with invalid credentials: {desc}")
  public void verifyLoginWithInvalidCredentials(String desc, RequestDto request, ExpectedDto expected) {
    assertTrue(emailPassLoginPage.isLoaded());
    emailPassLoginPage.login(request.getEmail(), request.getPassword());
    assertTrue(emailPassLoginPage.hasErrorMessage(expected.getMessage()));
  }
}
