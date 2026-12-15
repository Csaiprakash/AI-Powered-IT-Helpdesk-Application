package com.resolveai.ticket.security;

import org.springframework.security.oauth2.jwt.Jwt;

public final class AuthenticatedUserUtil {

    private AuthenticatedUserUtil() {
    }

    public static Long getUserId(Jwt jwt) {

        Number userId = jwt.getClaim("userId");

        return userId.longValue();
    }

    public static String getEmail(Jwt jwt) {

        return jwt.getSubject();
    }

    public static String getRole(Jwt jwt) {

        return jwt.getClaimAsString("role");
    }
}