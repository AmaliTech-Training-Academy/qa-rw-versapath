package api.tests;

import io.qameta.allure.Step;

import java.util.function.Supplier;

public abstract class BaseTest {

  @Step("{description}")
  static <T> T step(@SuppressWarnings("description") String description, Supplier<T> action) {
    return action.get();
  }
}

