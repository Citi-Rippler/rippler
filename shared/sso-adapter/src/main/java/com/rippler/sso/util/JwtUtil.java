package com.rippler.sso.util;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for JWT claim extraction.
 */
public class JwtUtil {

    /**
     * Extract a string claim from JWT.
     */
    public static String extractClaim(Jwt jwt, String claimName) {
        Object claim = jwt.getClaims().get(claimName);
        return claim != null ? claim.toString() : null;
    }

    /**
     * Extract a list claim from JWT and convert to comma-separated string.
     */
    @SuppressWarnings("unchecked")
    public static String extractListClaim(Jwt jwt, String claimName) {
        Object claim = jwt.getClaims().get(claimName);
        if (claim instanceof List) {
            return ((List<?>) claim).stream()
                    .map(Object::toString)
                    .collect(Collectors.joining(","));
        }
        return claim != null ? claim.toString() : null;
    }

    /**
     * Extract a list claim from JWT.
     */
    @SuppressWarnings("unchecked")
    public static List<String> extractListClaimAsList(Jwt jwt, String claimName) {
        Object claim = jwt.getClaims().get(claimName);
        if (claim instanceof List) {
            return ((List<?>) claim).stream()
                    .map(Object::toString)
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    /**
     * Check if JWT has a specific role.
     */
    public static boolean hasRole(Jwt jwt, String role) {
        List<String> roles = extractListClaimAsList(jwt, "roles");
        return roles.contains(role);
    }

    /**
     * Check if JWT has a specific permission.
     */
    public static boolean hasPermission(Jwt jwt, String permission) {
        List<String> permissions = extractListClaimAsList(jwt, "scp");
        return permissions.contains(permission);
    }

    /**
     * Get subject (user ID) from JWT.
     */
    public static String getSubject(Jwt jwt) {
        return jwt.getSubject();
    }

    /**
     * Get username from JWT.
     */
    public static String getUsername(Jwt jwt) {
        return extractClaim(jwt, "preferred_username");
    }

    /**
     * Get email from JWT.
     */
    public static String getEmail(Jwt jwt) {
        return extractClaim(jwt, "email");
    }
}
