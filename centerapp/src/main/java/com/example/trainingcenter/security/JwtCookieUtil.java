package com.example.trainingcenter.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class JwtCookieUtil {

    @Value("${application.security.jwt.cookie-name}")
    private String cookieName;

    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    @Value("${application.security.cookie.secure}")
    private boolean isSecure;

    @Value("${application.security.cookie.same-site}")
    private String sameSite;

    public ResponseCookie createJwtCookie(String token) {
        return ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(isSecure)
                .path("/")
                .maxAge(jwtExpiration / 1000) // maxAge is in seconds
                .sameSite(sameSite)
                .build();
    }

    public ResponseCookie getCleanJwtCookie() {
        return ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(isSecure)
                .path("/")
                .maxAge(0) // immediately expire
                .sameSite(sameSite)
                .build();
    }

    public String getCookieName() {
        return cookieName;
    }
}
