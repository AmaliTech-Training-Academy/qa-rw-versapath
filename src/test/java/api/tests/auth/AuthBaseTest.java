package api.tests.auth;

import com.api.dto.users.UserResponseDto;
import com.api.endpoint.AuthEndpoint;
import com.util.EndpointUtils;
import api.tests.BaseTest;

import io.qameta.allure.Epic;
import io.qameta.allure.Link;
import io.qameta.allure.Owner;
import io.qameta.allure.Story;
import io.qameta.allure.testng.Tag;

import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

@Epic("TRA-18: User Management & Security")
@Story("TRA-1: As a User, I want to be able to log in")
@Tag("Scenario: Verify user credentials and generate JWT")
@Owner("QA")
@Link(name = "Epic", url = "https://amali-tech.atlassian.net/browse/TRA-18")
@Link(name = "Story", url = "https://amali-tech.atlassian.net/browse/TRA-1")
@Link(name = "Subtask", url = "https://amali-tech.atlassian.net/browse/TRA-9")
public abstract class AuthBaseTest extends BaseTest {
  protected final AuthEndpoint authEndpoint = new AuthEndpoint();

  protected void compareUserListToEnsureNoUserWasRegistered(Runnable runnable) {
    // Query original user list
    List<UserResponseDto> originalList = EndpointUtils.getAllUsers(Map.of());
    // Make api call
    runnable.run();
    // Query the latest user list
    List<UserResponseDto> currentList = EndpointUtils.getAllUsers(Map.of());
    // Both lists should equal
    assertThat(originalList, is(equalTo(currentList)));
  }
}
