package e2e.providers;

import org.testng.annotations.DataProvider;

public class AuthDataProvider extends BaseDataProvider {

  @DataProvider(name = "login-success")
  public static Object[][] loginSuccess() {
    return load().login().success().stream()
      .map(e -> new Object[]{e.desc(), e.request(), e.expected()})
      .toArray(Object[][]::new);
  }

  @DataProvider(name = "login-fail")
  public static Object[][] loginFail() {
    return load().login().fail().stream()
      .map(e -> new Object[]{e.desc(), e.request(), e.expected()})
      .toArray(Object[][]::new);
  }
}
