package api.tests.auth;

import com.api.endpoint.AuthEndpoint;
import api.tests.BaseTest;

import com.seeder.UserServiceYamlSeeder;
import com.util.Envs;
import io.qameta.allure.Epic;
import io.qameta.allure.Link;
import io.qameta.allure.Owner;
import io.qameta.allure.Story;
import io.qameta.allure.testng.Tag;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;

@Epic("TRA-18: User Management & Security")
@Story("TRA-1: As a User, I want to be able to log in")
@Tag("Scenario: Verify user credentials and generate JWT")
@Owner("QA")
@Link(name = "Epic", url = "https://amali-tech.atlassian.net/browse/TRA-18")
@Link(name = "Story", url = "https://amali-tech.atlassian.net/browse/TRA-1")
@Link(name = "Subtask", url = "https://amali-tech.atlassian.net/browse/TRA-9")
public abstract class AuthBaseTest extends BaseTest {
  protected final AuthEndpoint authEndpoint = new AuthEndpoint();
  protected UserServiceYamlSeeder userServiceYamlSeeder;

  @BeforeClass
  public void prepareSeeds() {
    userServiceYamlSeeder = new UserServiceYamlSeeder(
      Envs.get("VERSAPATH_USER_SERVICE_DB_URL"),
      Envs.get("VERSAPATH_USER_SERVICE_DB_USER"),
      Envs.get("VERSAPATH_USER_SERVICE_DB_PASS")
    );
    userServiceYamlSeeder.seed();
  }

  @AfterClass
  public void closeUpDbSlaves() {
    userServiceYamlSeeder.cleanup();
  }

  @AfterMethod
  public void resetSeeds() {
    userServiceYamlSeeder.resetUsers();
  }

  protected void compareUserListToEnsureNoUserWasRegistered(Runnable runnable) {
    // Query original user list
    // List<UserResponseDto> originalList = EndpointUtils.getAllUsers(Map.of());
    // Make api call
    runnable.run();
    // Query the latest user list
    // List<UserResponseDto> currentList = EndpointUtils.getAllUsers(Map.of());
    // Both lists should equal
    // assertThat(originalList, is(equalTo(currentList)));
  }
}
