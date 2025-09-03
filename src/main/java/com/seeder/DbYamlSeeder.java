package com.seeder;

import com.seeder.dto.RootSeedDto;

import com.util.YamlLoader;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
public abstract class DbYamlSeeder {
  @Getter
  private static RootSeedDto seeds;
  private static ConcurrentMap<Class<? extends DbYamlSeeder>, HikariDataSource> registry;

  public DbYamlSeeder(String url, String user, String pwd) {
    mountSeeds();
    registerSource(url, user, pwd);
  }

  private void mountSeeds() {
    if (Objects.isNull(seeds)) {
      log.info("⌛ Extracting seeds from yaml file..");
      seeds = YamlLoader.extract("seeds.yaml", RootSeedDto.class);
      log.info("✅ Seeds extracted");
    } else log.info("Using seeds cache");
  }

  private void registerSource(String url, String user, String pwd) {
    if (Objects.isNull(registry))
      registry = new ConcurrentHashMap<>();
    if (!registry.containsKey(getClass()))
      registry.put(getClass(), new HikariDataSource(getConfig(url, user, pwd)));
  }

  Connection conn() throws SQLException {
    return registry.get(getClass()).getConnection();
  }

  public void disconnect() {
    HikariDataSource source = registry.get(getClass());
    if (Objects.nonNull(source) && source.isRunning())
      source.close();
  }

  public void cleanup() {
    disconnect();
    registry.remove(getClass());
  }

  protected static void initiateConnectionWithDatabaseLog() {
    log.info("Initiating connection with database...");
  }

  private HikariConfig getConfig(String url, String user, String pass) {
    HikariConfig config = new HikariConfig();
    config.setJdbcUrl(url);
    config.setUsername(user);
    config.setPassword(pass);
    config.setMaximumPoolSize(10);
    return config;
  }
}
