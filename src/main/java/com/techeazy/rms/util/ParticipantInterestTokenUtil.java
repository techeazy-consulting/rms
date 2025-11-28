package com.techeazy.rms.util;

import com.techeazy.rms.dto.DecodedInterestToken;
import com.techeazy.rms.model.enumeration.InterestStatus;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class ParticipantInterestTokenUtil {


    @Value("${jwt.secret}")
    private String secretKey;

    public String generateToken(Long participantId, String campaignIds, InterestStatus status) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

        return Jwts.builder()
                .claim("pid", participantId)
                .claim("campaignIds", campaignIds)
                .claim("status", status.name())
                .setExpiration(Date.from(Instant.now().plus(Duration.ofDays(10))))
                .signWith(key) // no deprecated SignatureAlgorithm param
                .compact();
    }

    public DecodedInterestToken decodeToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

        var claims = Jwts.parserBuilder()
                .setSigningKey(key) // no deprecated setSigningKey(byte[])
                .build()
                .parseClaimsJws(token)
                .getBody();

        return new DecodedInterestToken(
                Long.parseLong(claims.get("pid").toString()),
                claims.get("campaignIds").toString(),
                InterestStatus.valueOf(claims.get("status").toString())
        );
    }
}