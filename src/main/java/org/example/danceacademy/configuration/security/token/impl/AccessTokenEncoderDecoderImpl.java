package org.example.danceacademy.configuration.security.token.impl;

import org.example.danceacademy.configuration.security.token.AccessToken;
import org.example.danceacademy.configuration.security.token.TokenDecoder;
import org.example.danceacademy.configuration.security.token.TokenEncoder;
import org.example.danceacademy.configuration.security.token.exception.InvalidAccessTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AccessTokenEncoderDecoderImpl implements TokenEncoder, TokenDecoder {
    private static final String CLAIM_ROLES = "roles";
    private static final String CLAIM_USER_ID = "userId";

    private final Key key;
    private final long expiration;
    private final ChronoUnit expirationUnit;


    public AccessTokenEncoderDecoderImpl(@Value("${jwt.access-token.secret}") String secretKey
            , @Value("${jwt.access-token.exp}")long expiration
            , @Value("${jwt.access-token.exp-unit}")String expirationUnit) {
        this.expiration = expiration;
        this.expirationUnit = ChronoUnit.valueOf(expirationUnit.toUpperCase());

        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        this.key = Keys.hmacShaKeyFor(keyBytes);
   }

    @Override
    public String encode(AccessToken token) {
        Map<String, Object> claimsMap = new HashMap<>();
        populateClaims(token, claimsMap);

        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(token.getSubject())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(expiration, expirationUnit)))
                .addClaims(claimsMap)
                .signWith(key)
                .compact();
    }


    @Override
    public AccessToken decode(String tokenEncoded) {
        try {
            Jwt<?, Claims> jwt = Jwts.parserBuilder().setSigningKey(key).build()
                    .parseClaimsJws(tokenEncoded);
            Claims claims = jwt.getBody();

            return createTokenFromClaims(claims);
        } catch (JwtException e) {
            throw new InvalidAccessTokenException(e.getMessage());
        }
    }

    private void populateClaims(AccessToken token, Map<String, Object> claimsMap) {
        if (!CollectionUtils.isEmpty(token.getRoles())) {
            claimsMap.put(CLAIM_ROLES, token.getRoles());
        }
        if (token.getUserId() != 0) {
            claimsMap.put(CLAIM_USER_ID, token.getUserId());
        }
    }

    private AccessToken createTokenFromClaims(Claims claims) {
        String subject = claims.getSubject();
        List<String> roles = claims.get(CLAIM_ROLES, List.class);
        Integer userId = claims.get(CLAIM_USER_ID, Integer.class);

        return new AccessToken(subject, userId, roles);
    }
}
