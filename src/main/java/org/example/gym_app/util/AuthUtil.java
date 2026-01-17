package org.example.gym_app.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.mindrot.jbcrypt.BCrypt;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

public class AuthUtil {

    // Clé fixe pour le développement - en production, charger depuis config/env
    private static final String SECRET_STRING = "GymAppSecretKey2024VeryLongSecureKeyForJWT256Bits!";
    private static final Key JWT_KEY = new SecretKeySpec(
            SECRET_STRING.getBytes(StandardCharsets.UTF_8),
            SignatureAlgorithm.HS256.getJcaName()
    );
    private static final long EXP_MS = 1000L * 60 * 60 * 24; // 24h

    public static String hashPassword(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt(12));
    }

    public static boolean verifyPassword(String plain, String hash) {
        return BCrypt.checkpw(plain, hash);
    }

    public static String generateToken(String username, String role) {
        long now = System.currentTimeMillis();
        io.jsonwebtoken.JwtBuilder b = Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + EXP_MS))
                .signWith(JWT_KEY, SignatureAlgorithm.HS256);
        if (role != null) b.claim("role", role);
        return b.compact();
    }

    public static String getSecretDummy() {
        return java.util.Base64.getEncoder().encodeToString(JWT_KEY.getEncoded());
    }

    public static ParsedToken parseToken(String jwt) {
        try {
            Jws<Claims> jws = Jwts.parserBuilder()
                    .setSigningKey(JWT_KEY)
                    .build()
                    .parseClaimsJws(jwt);
            Claims c = jws.getBody();
            String username = c.getSubject();
            String role = c.get("role", String.class);
            return new ParsedToken(username, role);
        } catch (Exception e) {
            System.err.println("Token parsing error: " + e.getMessage());
            return null;
        }
    }

    public static class ParsedToken {
        public final String username;
        public final String role;

        public ParsedToken(String username, String role) {
            this.username = username;
            this.role = role;
        }
    }
}
