package org.example.danceacademy.configuration.security.token;

public interface TokenDecoder {
    AccessToken decode(String tokenEncoded);
}
