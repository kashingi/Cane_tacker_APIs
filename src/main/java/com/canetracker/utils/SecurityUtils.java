package com.canetracker.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
//Add annotations here
public class SecurityUtils {

    private SecurityUtils() {
        // Utility class
    }

    public static String getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }

        return principal.toString();
    }

    public static boolean isAdmin() {

        return hasRole("ADMIN");
    }
    public static boolean isOwner() {

        return hasRole("OWNER");
    }

    public static boolean isUser() {

        return hasRole("USER");
    }

    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> {
                    String authority = grantedAuthority.getAuthority();
                    if (authority == null) {
                        return false;
                    }
                    return authority.equalsIgnoreCase("ROLE_" + role)
                            || authority.equalsIgnoreCase(role);
                });
    }
}
