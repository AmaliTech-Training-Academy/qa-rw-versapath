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
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public final class MailTrapSmtpService {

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
    }, 3, 100);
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
    }, 3, 100);
  }

  public static Map<String, String> extractParts(String html) {
    Document doc = Jsoup.parse(html);
    Element link = doc.selectFirst("a[name=registration-invite]");

    if (Objects.isNull(link))
      throw new RuntimeException("Unable to find element with invite");

    Pattern pattern = Pattern.compile(
      "(https?://[^\\s\"'>?]+)\\?invite=([^&]+)&email=([^&\\s\"'>]+)",
      Pattern.CASE_INSENSITIVE
    );
    Matcher m = pattern.matcher(link.attr("href"));

    if (!m.find())
      throw new RuntimeException("Unable to parse invitation link");

    Map<String, String> result = new HashMap<>();
    result.put("uri", m.group(1));
    result.put("invite", m.group(2));
    result.put("email", m.group(3));

    return result;
  }

  public static List<Long> getMessageIds() {
    log.info("⌛ Retrieving existing email ids..");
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

        log.info("✅ Email ids retrieved");
        return ids;
      } catch (UnirestException e) {
        throw new RuntimeException(e);
      }
    }, 3, 500);
  }
}
