package api.providers;

import com.api.dto.SceneDto;
import com.util.Envs;

import org.testng.annotations.DataProvider;

public final class AuthDataProvider extends BaseDataProvider {

  @DataProvider(name = "send-invite")
  public static Object[][] sendInvite() {
    return load().registration().sendInvite().stream()
      .map(e -> {
        e.request().setEmail(dynamicEmail());
        return new Object[]{e.request(), e.expected()};
      })
      .toArray(Object[][]::new);
  }

  @DataProvider(name = "accept-invite")
  public static Object[][] acceptInvite() {
    return load().registration().acceptInvite().stream()
      .map(e -> new Object[]{getAnonymousNewUserRequest(e.desc()), e.request(), e.expected()})
      .toArray(Object[][]::new);
  }

  @DataProvider(name = "accept-invite-for-changed-user")
  public static Object[][] acceptInviteForChangedUser() {
    return load().registration().acceptInviteForChangedUser().stream()
      .map(e -> new Object[]{e.desc(), e.claims(), e.request(), e.expected()})
      .toArray(Object[][]::new);
  }

  @DataProvider(name = "send-invite-validation")
  public static Object[][] sendInviteValidation() {
    return load().registration().validateSendInvite().stream()
      .map(e -> new Object[]{e.desc(), e.request(), e.expected()})
      .toArray(Object[][]::new);
  }

  @DataProvider(name = "accept-invite-validation")
  public static Object[][] acceptInviteValidation() {
    return load().registration().validateAcceptInvite().stream()
      .map(e -> new Object[]{e.desc(), getAnonymousNewUserRequest(), e.request(), e.expected()})
      .toArray(Object[][]::new);
  }

  @DataProvider(name = "expired-invite-validation")
  public static Object[][] expiredInviteValidation() {
    SceneDto scene = load().registration().validateExpiredInvite();
    return new Object[][]{
      {getAnonymousNewUserRequest(), scene.request(), scene.expected()}
    };
  }

  @DataProvider(name = "only-admin-can-send-invite")
  public static Object[][] onlyAdminCanSendInvite() {
    return load().rbac().admin().stream()
      .map(e -> {
        e.request().setEmail(dynamicEmail());
        e.request().setRoleId(Envs.get("LEARNER_ROLE_ID"));
        return new Object[]{e.request(), e.expected()};
      })
      .toArray(Object[][]::new);
  }

  @DataProvider(name = "login-success")
  public static Object[][] loginSuccess() {
    return load().login().valid().stream()
      .map(e -> new Object[]{e.request(), e.expected()})
      .toArray(Object[][]::new);
  }

  @DataProvider(name = "login-fail")
  public static Object[][] loginFail() {
    return load().login().invalid().stream()
      .map(e -> new Object[]{e.request(), e.expected()})
      .toArray(Object[][]::new);
  }
}
