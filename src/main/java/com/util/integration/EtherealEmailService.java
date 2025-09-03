package com.util.integration;

import com.util.RetryUtils;

import lombok.extern.slf4j.Slf4j;

import javax.mail.*;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Function;
import java.util.stream.IntStream;

@Slf4j
public final class EtherealEmailService extends EmailService {
  private final static String SMTP_USER = "noe.carter@ethereal.email";
  private final static String SMTP_PASS = "QmdTjPVt4r1kJKSc5Y";
  private final static Properties configs;

  static {
    configs = new Properties();
    configs.put("mail.store.protocol", "imaps");
    configs.put("mail.imaps.host", "imap.ethereal.email");
    configs.put("mail.imaps.port", "993");
    configs.put("mail.imaps.ssl.enable", "true");
  }

  private static Store openStore() throws MessagingException {
    Session session = Session.getDefaultInstance(configs);
    Store store = session.getStore("imaps");

    store.connect("imap.ethereal.email", SMTP_USER, SMTP_PASS);
    return store;
  }

  private static Folder loadInbox(Store store) throws MessagingException {
    Folder inbox = store.getFolder("INBOX");
    inbox.open(Folder.READ_ONLY);
    return inbox;
  }

  private static String getHtmlContent(Part part) throws MessagingException, IOException {
    StringBuilder htmlBuilder = new StringBuilder();

    if (part.isMimeType("text/html"))
      htmlBuilder.append((String) part.getContent());
    else if (part.isMimeType("text/plain"))
      htmlBuilder.append("<pre>").append((String) part.getContent()).append("</pre>");
    else if (part.isMimeType("multipart/*")) {
      Multipart multipart = (Multipart) part.getContent();
      IntStream.range(0, multipart.getCount())
        .forEach(i -> {
          try {
            htmlBuilder.append(getHtmlContent(multipart.getBodyPart(i)));
          } catch (MessagingException | IOException e) {
            System.out.println(e.getMessage());
          }
        });
    }
    return htmlBuilder.toString();
  }

  public static Map<String, String> readLatestInviteParts() {
    return readLatestMessageParts(EmailService::extractPartsForRegInvite);
  }

  public static Map<String, String> readLatestResetParts() {
    return readLatestMessageParts(EmailService::extractPartsForReset);
  }

  private static Map<String, String> readLatestMessageParts(Function<String, Map<String, String>> extractor) {
    log.info("⌛ Retrieving existing emails..");
    return RetryUtils.withRetry(() -> {
      try (Store store = openStore(); Folder inbox = loadInbox(store)) {
        Message[] messages = inbox.getMessages();
        if (Objects.isNull(messages) || messages.length == 0)
          throw new IllegalStateException("Message inbox can't be empty");

        log.info("⌛ Accessing the latest email in the folder..");
        Message message = messages[messages.length - 1];

        log.info("⌛ Reading latest email content..");
        String html = getHtmlContent(message);

        return extractor.apply(html);
      } catch (MessagingException | IOException e) {
        throw new RuntimeException(e);
      }
    }, 3, 300);
  }
}
