package com.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.function.Supplier;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RetryUtils {

  public static <T> T withRetry(Supplier<T> action, int maxRetries, long backoffMillis) {
    int attempt = 0;

    while (true) {
      try {
        return action.get();
      } catch (Exception ex) {
        attempt++;

        if (attempt >= maxRetries) throw (RuntimeException) ex;

        try {
          //noinspection BusyWait
          Thread.sleep(backoffMillis * attempt);
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          throw new RuntimeException("Interrupted during retry", ie);
        }
      }
    }
  }

  public static void withRetry(Runnable action, int maxRetries, long backoffMillis) {
    withRetry(() -> {
      action.run();
      return null;
    }, maxRetries, backoffMillis);
  }
}
