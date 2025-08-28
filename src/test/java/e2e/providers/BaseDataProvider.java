package e2e.providers;

import com.e2e.dto.RootDto;
import com.util.Envs;
import com.util.YamlLoader;

import java.util.Objects;

public abstract class BaseDataProvider {

  private static RootDto rootSource;

  public static RootDto load() {
    if (Objects.isNull(rootSource))
      rootSource = YamlLoader.extract(Envs.get("E2E_TEST_DATA_SOURCE"), RootDto.class);
    return rootSource;
  }
}
