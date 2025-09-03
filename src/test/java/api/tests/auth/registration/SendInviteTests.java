package api.tests.auth.registration;

import api.providers.AuthDataProvider;
import api.tests.auth.AuthBaseTest;
import com.api.dto.ExpectedDto;
import com.api.dto.RequestDto;
import com.api.dto.auth.register.RegisteredUserResponseDto;
import com.util.Envs;
import com.util.JwtUtils;
import com.util.integration.EtherealEmailService;

import com.mashape.unirest.http.exceptions.UnirestException;
import io.jsonwebtoken.Claims;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.Set;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertEquals;

public class SendInviteTests extends AuthBaseTest {

  @Test(dataProvider = "only-admin-can-send-invite", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.CRITICAL)
  @Description("Verify only admin can invite users")
  void verifyOnlyAdminCanSendInvite(RequestDto request, ExpectedDto expected) {
    compareUserListToEnsureNoUserWasRegistered(() -> authEndpoint
      .inviteUser(
        JwtUtils.generateValidAccessToken(request.getRoleName()),
        request.sendInvite(),
        expected.getStatus()
      )
      .then()
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
      .extract()
      .response()
    );
  }

  @Test(dataProvider = "send-invite-validation", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.CRITICAL)
  @Description("Verify user registration fails given {desc}")
  void verifyRegistrationIsValidated(String desc, RequestDto req, ExpectedDto expected) {
    compareUserListToEnsureNoUserWasRegistered(() -> authEndpoint
      .inviteUser(
        JwtUtils.generateValidAccessToken("admin"),
        req.sendInvite(),
        expected.getStatus()
      )
      .then()
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
    );
  }

  @Test(dataProvider = "send-invite", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.CRITICAL)
  @Description("Verify admin can register new users")
  void verifyAdminCanRegisterUser(RequestDto request, ExpectedDto expected) {
    // Fetch default user list
    // List<UserResponseDto> originalList = EndpointUtils.getAllUsers(Map.of());

    // Register new user
    RegisteredUserResponseDto regUser = authEndpoint.inviteUser(
        JwtUtils.generateValidAccessToken("admin"),
        request.sendInvite(),
        expected.getStatus()
      )
      .then()
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
      .body("data.email", equalTo(request.getEmail()))
      .extract()
      .jsonPath()
      .getObject("data", RegisteredUserResponseDto.class);

    // Fetch user list after registration
    // List<UserResponseDto> currentList = EndpointUtils.getAllUsers(Map.of());

    // After registration, the original user list should be different from the current one
    // assertThat(originalList, is(not(equalTo(currentList))));

    // Filter out the registered user
    // Optional<UserResponseDto> registeredUser = currentList.stream()
    //   .filter(user -> regUser.id().equals(user.id()))
    //   .findFirst();

    // registeredUser should not be null
    // assertTrue(registeredUser.isPresent());

    // Remove the registered user from the current user list and recompare the lists
    // currentList.remove(registeredUser.get());
    // assertThat(originalList, is(equalTo(currentList)));

    // Finally, assert registered info against response and provided details
    assertEquals(regUser.email(), request.getEmail());
    // assertEquals(registeredUser.get().email(), request.getEmail());
    // assertEquals(registeredUser.get().role(), expected.getRoleName());
  }

  @Test(dataProvider = "send-invite", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.CRITICAL)
  @Description("Verify registration invites are being sent upon successful registration")
  void verifyInvitesAreBeingSent(RequestDto request, ExpectedDto expected) throws UnirestException {
    // Register new user
    RegisteredUserResponseDto regUser = authEndpoint.inviteUser(
        JwtUtils.generateValidAccessToken("admin"),
        request.sendInvite(),
        expected.getStatus()
      )
      .then()
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
      .extract()
      .jsonPath()
      .getObject("data", RegisteredUserResponseDto.class);

    // Read registration invite from the email
    Map<String, String> parts = EtherealEmailService.readLatestInviteParts();

    assertEquals(parts.get("uri"), Envs.get("REGISTRATION_FE_URI"));
    assertEquals(parts.get("email"), regUser.email());

    // Decrypt the invite and assert its content
    Claims claims = JwtUtils.parseInvite(parts.get("invite"));
    assertEquals(Set.of("sub", "email", "iat", "exp"), claims.keySet());
    assertEquals(claims.getSubject(), regUser.id());
    assertEquals(claims.get("email", String.class), regUser.email());
  }
}
