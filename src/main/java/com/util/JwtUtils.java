package com.util;

import com.api.dto.auth.AuthClaimsDto;
import com.api.dto.auth.register.RegInviteClaimsDto;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.security.Key;
import java.util.Date;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtUtils {

  private static Key key(String jwtSecret) {
    return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
  }

  public static String generateAccessToken(AuthClaimsDto claims, String secret, Date issuedAt, Date expiredAt) {
    return Jwts.builder()
      .subject(claims.id())
      .claims(claims.otherClaims())
      .issuedAt(issuedAt)
      .expiration(expiredAt)
      .signWith(key(secret))
      .compact();
  }

  public static Claims parseInvite(String invite) {
    return Jwts.parser()
      .verifyWith(Keys.hmacShaKeyFor(Envs.JWT_REG_INVITE_SECRET.getBytes()))
      .build()
      .parseSignedClaims(invite)
      .getPayload();
  }

  public static String generateRegInvite(RegInviteClaimsDto claims, String secret, Date issuedAt, Date expiredAt) {
    return Jwts.builder()
      .subject(claims.id())
      .claim("email", claims.email())
      .claim("roleId", claims.roleId())
      .issuedAt(issuedAt)
      .expiration(expiredAt)
      .signWith(Keys.hmacShaKeyFor(secret.getBytes()), Jwts.SIG.HS256)
      .compact();
  }

  public static String generateValidRegInvite(RegInviteClaimsDto claims) {
    return generateRegInvite(claims, Envs.JWT_REG_INVITE_SECRET, TimeUtils.now(), TimeUtils.next15Min());
  }

  public static String generateValidAccessToken(String role) {
    return switch (role.toLowerCase()) {
      case "admin" -> generateAccessToken(
        new AuthClaimsDto(Envs.get("ADMIN_ID"), Envs.get("ADMIN_EMAIL"), "Admin User", "ADMIN"),
        Envs.JWT_ACCESS_TOKEN_SECRET,
        TimeUtils.now(),
        TimeUtils.next15Min()
      );
      case "manager" -> generateAccessToken(
        new AuthClaimsDto(Envs.get("MANAGER_ID"), Envs.get("MANAGER_EMAIL"), "Manager User", "MANAGER"),
        Envs.JWT_ACCESS_TOKEN_SECRET,
        TimeUtils.now(),
        TimeUtils.next15Min()
      );
      case "mentor" -> generateAccessToken(
        new AuthClaimsDto(Envs.get("MENTOR_ID"), Envs.get("MENTOR_EMAIL"), "Mentor User", "MENTOR"),
        Envs.JWT_ACCESS_TOKEN_SECRET,
        TimeUtils.now(),
        TimeUtils.next15Min()
      );
      case "learner" -> generateAccessToken(
        new AuthClaimsDto(Envs.get("LEARNER_ID"), Envs.get("LEARNER_EMAIL"), "Learner User", "LEARNER"),
        Envs.JWT_ACCESS_TOKEN_SECRET,
        TimeUtils.now(),
        TimeUtils.next15Min()
      );
      default -> throw new RuntimeException(FormatUtils.f("Unknown role~{}", role));
    };
  }
}
