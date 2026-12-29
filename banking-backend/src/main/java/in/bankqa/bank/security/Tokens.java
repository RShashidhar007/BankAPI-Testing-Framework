package in.bankqa.bank.security;

import in.bankqa.bank.dto.Api.*;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

@Component
public class Tokens {
    private final SecretKey key;
    private final long ttl;

    public Tokens(@Value("${bank.secret}") String secret, @Value("${bank.ttl}") long ttl) {
        key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.ttl = ttl;
    }

    public Session issue(Principal user) {
        var now = new Date();
        String token =
                Jwts.builder()
                        .issuer("bankqa")
                        .subject(Long.toString(user.id()))
                        .issuedAt(now)
                        .expiration(new Date(now.getTime() + ttl * 1000))
                        .claim("email", user.email())
                        .claim("role", user.role())
                        .signWith(key)
                        .compact();
        return new Session(token, ttl, user);
    }

    public Principal read(String token) {
        var c =
                Jwts.parser()
                        .verifyWith(key)
                        .requireIssuer("bankqa")
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();
        if (c.getExpiration() == null) throw new JwtException("Expiration required");
        return new Principal(
                Long.parseLong(c.getSubject()),
                c.get("email", String.class),
                c.get("role", String.class));
    }
}
