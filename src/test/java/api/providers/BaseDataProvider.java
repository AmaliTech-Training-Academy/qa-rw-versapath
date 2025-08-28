package api.providers;

import com.api.dto.RequestDto;
import com.api.dto.RootDto;
import com.util.Envs;
import com.util.YamlLoader;

import java.util.Objects;

public abstract class BaseDataProvider {

  private static RootDto rootSource;

  public static RootDto load() {
    if (Objects.isNull(rootSource))
      rootSource = YamlLoader.extract(Envs.get("API_TEST_DATA_SOURCE"), RootDto.class);
    return rootSource;
  }

  static String dynamicEmail() {
    try {
      Thread.sleep(2L);
    } catch (InterruptedException ignored) {
    }
    return "testUser_" + System.currentTimeMillis() + "@example.com";
  }

  static RequestDto getAnonymousNewUserRequest(String role) {
    return RequestDto.builder()
      .email(dynamicEmail())
      .roleId(
        switch (role.toLowerCase()) {
          case "admin" -> Envs.get("ADMIN_ROLE_ID");
          case "manager" -> Envs.get("MANAGER_ROLE_ID");
          case "mentor" -> Envs.get("MENTOR_ROLE_ID");
          default -> Envs.get("LEARNER_ROLE_ID");
        })
      .roleName(role.toUpperCase())
      .build();
  }

  static RequestDto getAnonymousNewUserRequest() {
    return getAnonymousNewUserRequest("learner");
  }
}
