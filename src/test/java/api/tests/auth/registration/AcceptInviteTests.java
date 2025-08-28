package api.tests.auth.registration;

import api.providers.AuthDataProvider;
import api.tests.auth.AuthBaseTest;
import com.api.dto.ExpectedDto;
import com.api.dto.RequestDto;
import com.api.dto.auth.register.RegInviteClaimsDto;
import com.api.dto.auth.register.RegisteredUserResponseDto;
import com.api.dto.users.UserResponseDto;
import com.util.EndpointUtils;
import com.util.Envs;
import com.util.JwtUtils;
import com.util.TimeUtils;

import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertEquals;

public class AcceptInviteTests extends AuthBaseTest {

  @Test(dataProvider = "accept-invite-for-changed-user", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.CRITICAL)
  @Description("Verify registration invite fails when signed user is {desc}")
  void verifyAcceptInviteWhenUserHasBeenChanged(String desc,
                                                RegInviteClaimsDto claims,
                                                RequestDto request,
                                                ExpectedDto expected) {
    // Generate registration invite
    String invite = JwtUtils.generateValidRegInvite(claims);

    // Now, attempt to complete registration
    compareUserListToEnsureNoUserWasRegistered(() -> authEndpoint
      .acceptInvite(invite, request.acceptInvite(), expected.getStatus())
      .then()
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
    );
  }

  @Test(dataProvider = "accept-invite-validation", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.CRITICAL)
  @Description("Verify completing registration fails given {desc}")
  void verifyAcceptInviteFlowIsValidated(String desc, RequestDto inviteReq, RequestDto request, ExpectedDto expected) {
    // Generate registration invite for the registered user
    String invite = EndpointUtils.registerUserAndGetInvite(inviteReq);
    // Now, attempt to complete registration
    compareUserListToEnsureNoUserWasRegistered(() -> authEndpoint
      .acceptInvite(invite, request.acceptInvite(), expected.getStatus())
      .then()
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
    );
  }

  @Test(dataProvider = "expired-invite-validation", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.CRITICAL)
  @Description("Verify expired registration invite is validated and rejected")
  void verifyAcceptInviteFailsGivenExpiredInvite(RequestDto inviteReq, RequestDto request, ExpectedDto expected) {
    // Register user and get user ID
    String id = EndpointUtils.registerUserAndGetId(JwtUtils.generateValidAccessToken("admin"),
                                                   inviteReq,
                                                   ExpectedDto.builder()
                                                     .schema("api/schemas/auth/registration/registered.json")
                                                     .status(201)
                                                     .build()
    );
    // Now, let's generate an expired registration invite
    String invite = JwtUtils.generateRegInvite(inviteReq.inviteClaims(id),
                                               Envs.JWT_REG_INVITE_SECRET,
                                               TimeUtils.past15Min(),
                                               TimeUtils.earlier(100L)
    );
    // Now, attempt to complete registration
    compareUserListToEnsureNoUserWasRegistered(() -> authEndpoint
      .acceptInvite(invite, request.acceptInvite(), expected.getStatus())
      .then()
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
    );
  }

  @Test(dataProvider = "accept-invite", dataProviderClass = AuthDataProvider.class)
  @Severity(SeverityLevel.CRITICAL)
  @Description("Verify user can complete registration given valid invite token")
  void verifyAcceptInviteFlow(RequestDto inviteReq, RequestDto request, ExpectedDto expected) {
    // Generate registration invite for the registered user
    String invite = EndpointUtils.registerUserAndGetInvite(inviteReq);

    // Fetch default user list
    List<UserResponseDto> originalList = EndpointUtils.getAllUsers(Map.of());

    // Now, complete registration
    RegisteredUserResponseDto regUser = authEndpoint
      .acceptInvite(invite, request.acceptInvite(), expected.getStatus())
      .then()
      .body(matchesJsonSchemaInClasspath(expected.getSchema()))
      .body("status", equalTo("ACTIVE"))
      .extract()
      .as(RegisteredUserResponseDto.class);

    // Fetch user list after registration
    List<UserResponseDto> currentList = EndpointUtils.getAllUsers(Map.of());

    // After registration, the original user list should be different from the current one
    // But size should be the same
    assertThat(originalList, is(not(equalTo(currentList))));
    assertThat(originalList.size(), equalTo(currentList.size()));

    // Filter out the registered user
    Optional<UserResponseDto> registeredUser = currentList.stream()
      .filter(user -> regUser.id().equals(user.id()))
      .findFirst();

    // registeredUser should not be null
    Assert.assertTrue(registeredUser.isPresent());

    // Remove registered user and recompare the lists
    originalList.remove(registeredUser.get());
    currentList.remove(registeredUser.get());
    assertThat(originalList, is(equalTo(currentList)));

    // Finally, assert registered info against response and provided details
    assertEquals(regUser.email(), inviteReq.getEmail());
    assertEquals(registeredUser.get().email(), inviteReq.getEmail());
    assertEquals(registeredUser.get().role(), inviteReq.getRoleName());
  }
}
