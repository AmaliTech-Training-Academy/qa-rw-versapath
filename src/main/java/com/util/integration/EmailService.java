package com.util.integration;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public abstract class EmailService {

  private static void emailContentExtractedAndParsed() {
    log.info("✅ Email content extracted and parsed");
  }

  protected static Map<String, String> extractPartsForRegInvite(String html) {
    Pattern pattern = Pattern.compile(
      "(https?://[^\\s\"'>?]+)\\?invite=([^&]+)&email=([^&\\s\"'>]+)",
      Pattern.CASE_INSENSITIVE
    );
    Matcher m = extractParts(html, pattern, "a:contains(Accept Invitation)");
    Map<String, String> result = new HashMap<>();

    result.put("uri", m.group(1));
    result.put("invite", m.group(2));
    result.put("email", m.group(3));

    emailContentExtractedAndParsed();
    return result;
  }

  protected static Map<String, String> extractPartsForReset(String html) {
    Pattern pattern = Pattern.compile(
      "(https?://[^\\s\"'>?]+)\\?reset=([^&]+)",
      Pattern.CASE_INSENSITIVE
    );
    Matcher m = extractParts(html, pattern, "a:contains(Reset Password)");
    Map<String, String> result = new HashMap<>();

    result.put("uri", m.group(1));
    result.put("resetToken", m.group(2));

    emailContentExtractedAndParsed();
    return result;
  }

  private static Matcher extractParts(String html, Pattern pattern, String locator) {
    log.info("⌛ Extracting email content..");
    Document doc = Jsoup.parse(html);
    Element link = doc.selectFirst(locator);

    if (Objects.isNull(link))
      throw new RuntimeException("Unable to find element with invite");

    Matcher m = pattern.matcher(link.attr("href"));
    if (!m.find())
      throw new RuntimeException("Unable to parse invitation link");
    return m;
  }
}
