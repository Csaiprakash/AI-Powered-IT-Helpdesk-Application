package com.resolveai.gateway.security;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

public class JwtClaimsValidator implements OAuth2TokenValidator<Jwt> {

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        String subject = jwt.getSubject();
        Object userId = jwt.getClaim("userId");
        Object role = jwt.getClaim("role");

        if (subject == null || subject.isBlank()) {
            return failure("Invalid subject");
        }

        if (!(userId instanceof Integer || userId instanceof Long)) {
            return failure("Invalid user ID");
        }

        if (((Number) userId).longValue() <= 0) {
            return failure("User ID must be positive");
        }

        if (!"ROLE_EMPLOYEE".equals(role) &&
                !"ROLE_ADMIN".equals(role)) {
            return failure("Invalid user role");
        }

        if (jwt.getExpiresAt() == null) {
            return failure("Expiration claim is missing");
        }

        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult failure(String message) {

        OAuth2Error error = new OAuth2Error(
                "invalid_token",
                message,
                null
        );

        return OAuth2TokenValidatorResult.failure(error);
    }
}