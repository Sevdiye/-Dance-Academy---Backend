package org.example.danceacademy.configuration.security.token;

public interface TokenEncoder {
    String encode(AccessToken token);
}
