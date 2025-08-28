package com.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Date;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TimeUtils {

  public static Date now() {
    return new Date(System.currentTimeMillis());
  }

  public static Date next15Min() {
    return later(15 * 60 * 1000);
  }

  public static Date past15Min() {
    return earlier(15 * 60 * 1000);
  }

  public static Date earlier(long millis) {
    return new Date(System.currentTimeMillis() - millis);
  }

  public static Date later(long millis) {
    return new Date(System.currentTimeMillis() + millis);
  }
}
