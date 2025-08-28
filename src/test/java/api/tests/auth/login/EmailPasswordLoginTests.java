package api.tests.auth.login;

import api.providers.AuthDataProvider;
import api.tests.auth.AuthBaseTest;
import com.api.dto.ExpectedDto;
import com.api.dto.RequestDto;
import com.api.specs.AuthRequestSpecs;
import com.util.Envs;
import com.util.JwtUtils;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

public class EmailPasswordLoginTests extends AuthBaseTest {

  @Test(dataProvider = "login-success", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.BLOCKER)
  @Description("Verify {desc} can log in successfully with valid credentials")
  void verifySuccessfulLogin(String desc, RequestDto request, ExpectedDto expected) {
    authEndpoint.authenticateUser(request.credentials(), expected.getStatus())
      .then()
      .cookie("token", not(nullValue()))
      .header("Authorization", nullValue())
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
      .body("data.user.role", equalTo(expected.getRoleName()));
  }

  @Test
  @Severity(SeverityLevel.NORMAL)
  @Description("Verify user cannot be allowed to login again when still have valid access token")
  void verifyUserCannotLoginAgainWhenStillHaveValidAccessToken() {
    RequestDto request = RequestDto.builder()
      .email(Envs.get("ADMIN_EMAIL"))
      .password(Envs.get("ANY_USER_PASS"))
      .build();
    String accessToken = JwtUtils.generateValidAccessToken("admin");

    given()
      .spec(AuthRequestSpecs.withAuthSpec(accessToken))
      .body(request.credentials())
      .when()
      .post("/login")
      .then()
      .statusCode(302)
      .cookie("token", equalTo(accessToken));
  }

  @Test(dataProvider = "login-fail", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.BLOCKER)
  @Description("Verify login fails with {desc}")
  void verifyLoginIsValidated(String desc, RequestDto request, ExpectedDto expected) {
    authEndpoint.authenticateUser(request.credentials(), expected.getStatus())
      .then()
      .cookie("token", nullValue())
      .header("Authorization", nullValue())
      .body(matchesJsonSchemaInClasspath(expected.getSchema()));
  }
}
