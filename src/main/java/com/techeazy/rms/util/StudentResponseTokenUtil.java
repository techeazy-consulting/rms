package com.techeazy.rms.util;

import com.techeazy.rms.dto.DecodedStudentResponseToken;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

@Component
public class StudentResponseTokenUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    public String generateToken(Long participantId, String studentId, String classId, String trackerName, Integer expirationDays) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        int defaultExpirationDays = (expirationDays != null) ? expirationDays : 10;

        // Step 1: current date + N days
        LocalDate expiryDate = LocalDate.now().plusDays(defaultExpirationDays);

        // Step 2: set time to end of the day (23:59:59.999)
        Instant expiryInstant = expiryDate
                .atTime(LocalTime.MAX)
                .atZone(ZoneId.systemDefault())
                .toInstant();

        // Step 3: build token
        var jwtBuilder = Jwts.builder()
                .claim("studentId", studentId)
                .claim("classId", classId)
                .setExpiration(Date.from(expiryInstant))
                .signWith(key);

        // Optional claims
        if (participantId != null) {
            jwtBuilder.claim("pid", participantId);
        }

        if (trackerName != null) {
            jwtBuilder.claim("trackerName", trackerName);
        }

        return jwtBuilder.compact();
    }


    public DecodedStudentResponseToken decodeToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

        var claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        // Handle pid safely
        Long pid = null;
        Object pidClaim = claims.get("pid");
        if (pidClaim != null) {
            pid = Long.parseLong(pidClaim.toString());
        }

        // Handle trackerName safely
        String trackerName = null;
        Object trackerNameClaim = claims.get("trackerName");
        if (trackerNameClaim != null) {
            trackerName = trackerNameClaim.toString();
        }

        return new DecodedStudentResponseToken(
                pid, // this can be null
                claims.get("studentId").toString(),
                claims.get("classId").toString(),
                trackerName
        );
    }


    public boolean isTokenExpired(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

            var claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            Date expirationDate = claims.getExpiration();
            return expirationDate.before(new Date()); // true = expired, false = valid
        } catch (Exception e) {
            // If parsing fails (e.g., invalid signature or malformed token), treat as expired
            return true;
        }
    }
}
