package com.util;

import io.github.cdimascio.dotenv.Dotenv;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Envs {
  // Load environment variables file
  private static final Dotenv $ = Dotenv.configure()
    .directory(".")
    .filename(".env")
    .ignoreIfMissing()
    .load();

  // Selenoid Hub URI
  public static final String SELENOID_HUB_URI = $.get("SELENOID_HUB_URI");

  public static final String JWT_ACCESS_TOKEN_SECRET = $.get("JWT_ACCESS_TOKEN_SECRET");
  public static final String JWT_REG_INVITE_SECRET = $.get("JWT_REG_INVITE_SECRET");

  // AUT BasePage URI
  public static final String API_BASE_URI = $.get("API_BASE_URI");
  public static final String E2E_BASE_URI = $.get("E2E_BASE_URI");

  public static String get(String key) {
    return $.get(key);
  }
}
