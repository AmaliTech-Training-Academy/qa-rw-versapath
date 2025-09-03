package com.util.integration;

import com.util.Envs;
import com.util.FormatUtils;
import com.util.RetryUtils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.JsonNode;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.exceptions.UnirestException;
import org.json.JSONArray;

import java.util.*;
import java.util.stream.IntStream;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public final class MailTrapSmtpService extends EmailService {

  private static final String baseUri = FormatUtils.f(
    "{}/api/accounts/{}/inboxes/{}",
    Envs.get("MAILTRAP_DOMAIN"),
    Envs.get("MAILTRAP_ACCOUNT"),
    Envs.get("MAILTRAP_INBOX")
  );
  private static final String apiToken = Envs.get("MAILTRAP_API_TOKEN");

  private static void raiseIfNotOkay(HttpResponse<?> resp) {
    if (resp.getStatus() != 200)
      throw new RuntimeException("Mailtrap API error " + resp.getStatus() + ": " + resp.getBody());
  }

  public static void clearAllMessages() {
    RetryUtils.withRetry(() -> {
      try {
        log.info("⌛ Deleting pre-existing emails..");

        HttpResponse<JsonNode> response = Unirest.patch(baseUri + "/clean")
          .header("Api-Token", apiToken)
          .header("Content-Type", "application/json")
          .body("{}")
          .asJson();

        raiseIfNotOkay(response);
        log.info("✅ All emails deleted");
      } catch (UnirestException e) {
        throw new RuntimeException(e);
      }
    }, 3, 300);
  }

  public static String getMessageContent(long messageId) {
    log.info("⌛ Retrieving email~{} content..", messageId);
    return RetryUtils.withRetry(() -> {
      try {
        HttpResponse<String> response = Unirest
          .get(FormatUtils.f("{}/messages/{}/body.html", baseUri, messageId))
          .header("Accept", "text/plain, application/json")
          .header("Api-Token", apiToken)
          .asString();

        raiseIfNotOkay(response);
        log.info("✅ Email~{} content fetched", messageId);
        return response.getBody();
      } catch (UnirestException e) {
        throw new RuntimeException(e);
      }
    }, 3, 300);
  }

  public static List<Long> getMessageIds() {
    log.info("⌛ Retrieving existing emails..");
    return RetryUtils.withRetry(() -> {
      try {
        HttpResponse<JsonNode> response = Unirest.get(baseUri + "/messages")
          .header("Accept", "application/json")
          .header("Api-Token", apiToken)
          .asJson();

        raiseIfNotOkay(response);

        JSONArray messages = response.getBody().getArray();
        List<Long> ids = IntStream.range(0, messages.length())
          .mapToObj(messages::getJSONObject)
          .filter(obj -> obj
            .optString("subject", "")
            .contains(Envs.get("REGISTRATION_EMAIL_SUBJECT")))
          .map(obj -> obj.getLong("id"))
          .toList();

        log.info("✅ Emails retrieved");
        return ids;
      } catch (UnirestException e) {
        throw new RuntimeException(e);
      }
    }, 3, 300);
  }
}
