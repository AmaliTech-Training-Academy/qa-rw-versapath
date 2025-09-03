package com.seeder;

import com.seeder.dto.RoleSeedDto;
import com.seeder.dto.UserSeedDto;
import com.util.Envs;

import lombok.extern.slf4j.Slf4j;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;

@Slf4j
public final class UserServiceYamlSeeder extends DbYamlSeeder {

  public UserServiceYamlSeeder(String url, String user, String pwd) {
    super(url, user, pwd);
  }

  public void seedUsers() {
    log.info("Starting users seeding job...");
    initiateConnectionWithDatabaseLog();

    try {
      String sql = "INSERT INTO users (id, email, username, full_name, last_name, status, role_id, password) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
      try (PreparedStatement preparedStatement = conn().prepareStatement(sql)) {
        for (UserSeedDto user : getSeeds().users()) {
          preparedStatement.setObject(1, UUID.fromString(user.id()));
          preparedStatement.setString(2, user.email());
          preparedStatement.setString(3, user.username());
          preparedStatement.setString(4, user.firstname());
          preparedStatement.setString(5, user.lastname());
          preparedStatement.setString(6, user.status());
          preparedStatement.setObject(7, UUID.fromString(user.roleId()));
          preparedStatement.setString(8, user.password());
          preparedStatement.executeUpdate();
        }
      }
      log.info("✅ Users seeded successfully.");
    } catch (Exception e) {
      log.error("Users seed job failed: {}", e.getMessage());
    }
  }

  public void seedRoles() {
    log.info("Starting roles seed job...");
    initiateConnectionWithDatabaseLog();

    try {
      String sql = "INSERT INTO roles (id, role_name, description) VALUES (?, ?, ?)";
      try (PreparedStatement preparedStatement = conn().prepareStatement(sql)) {
        for (RoleSeedDto role : getSeeds().roles()) {
          preparedStatement.setObject(1, UUID.fromString(role.id()));
          preparedStatement.setString(2, role.name());
          preparedStatement.setString(3, role.description());
          preparedStatement.executeUpdate();
        }
      }
      log.info("✅ Roles seeded successfully.");
    } catch (Exception e) {
      log.error("Roles seed job failed: {}", e.getMessage());
    }
  }

  public void seed() {
    purge();
    seedRoles();
    seedUsers();
  }

  public void addUnconfirmedUser(String email, String roleId) {
    log.info("Adding unconfirmed user~[<email={} & roleId={}>]..", email, roleId);
    initiateConnectionWithDatabaseLog();
    try {
      String sql = "INSERT INTO users (email, role_id, status) VALUES (?, ?, ?)";
      try (PreparedStatement preparedStatement = conn().prepareStatement(sql)) {
        preparedStatement.setString(1, email);
        preparedStatement.setString(2, roleId);
        preparedStatement.setString(3, "PENDING");
        preparedStatement.executeUpdate();
      }
      log.info("✅ Unconfirmed user~{} successfully seed.", email);
    } catch (Exception e) {
      log.error("Unable to seed unconfirmed users~{}: {}", email, e.getMessage());
    }
  }

  public void resetUsers() {
    log.info("Starting users reset job...");
    initiateConnectionWithDatabaseLog();

    try {
      List<UUID> keepIds = List.of(
        UUID.fromString(Envs.get("ADMIN_ID")),
        UUID.fromString(Envs.get("ADMIN2_ID")),
        UUID.fromString(Envs.get("INACTIVE_ADMIN_ID")),

        UUID.fromString(Envs.get("MANAGER_ID")),
        UUID.fromString(Envs.get("MANAGER2_ID")),
        UUID.fromString(Envs.get("INACTIVE_MANAGER_ID")),

        UUID.fromString(Envs.get("MENTOR_ID")),
        UUID.fromString(Envs.get("MENTOR2_ID")),
        UUID.fromString(Envs.get("INACTIVE_MENTOR_ID")),

        UUID.fromString(Envs.get("LEARNER_ID")),
        UUID.fromString(Envs.get("LEARNER2_ID")),
        UUID.fromString(Envs.get("INACTIVE_LEARNER_ID"))
      );

      String placeholders = String.join(",", Collections.nCopies(keepIds.size(), "?"));
      String sql = "DELETE FROM users WHERE id NOT IN (" + placeholders + ")";

      try (PreparedStatement statement = conn().prepareStatement(sql)) {
        for (int i = 0; i < keepIds.size(); i++)
          statement.setObject(i + 1, keepIds.get(i));
        statement.executeUpdate();
        log.info("✅ Users reset successfully.");
      }
    } catch (Exception e) {
      log.error("Users reset job failed: {}", e.getMessage());
      throw new RuntimeException(e.getMessage());
    }
  }

  public void purge() {
    log.info("Starting purge job...");
    initiateConnectionWithDatabaseLog();

    try {
      List<Map<String, String>> queries = List.of(
        Map.of("users", "DELETE FROM users"),
        Map.of("roles", "DELETE FROM roles")
      );
      queries.forEach(query -> query
        .forEach((key, value) -> {
          try (PreparedStatement statement = conn().prepareStatement(value)) {
            log.info("Purging {}..", key);
            statement.execute();
            log.info("{} purged successfully", key);
          } catch (SQLException e) {
            log.info("Failed to purge {}: {}", key, e.getMessage());
            throw new RuntimeException(e.getMessage());
          }
        })
      );
      log.info("Purge job completed");
    } catch (Exception e) {
      log.error("Purge job failed: {}", e.getMessage());
      throw new RuntimeException(e.getMessage());
    }
  }
}

