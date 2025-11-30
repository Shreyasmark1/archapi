package com.thegoweb.archapi.security.session;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class UserSession {

    public static void setUser(Authentication auth) {
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    public static void logOut(){
        SecurityContextHolder.clearContext();
    }

    public static boolean isUserAuthenticated() {
        return getUserSession() != null;
    }

    public static Session getUserSession() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken) {
            throw new RuntimeException("Anonymous authentication is not allowed");
        }

        return (Session) authentication.getPrincipal();
    }

    public static long getUserRid(){
        return getUserSession().getUserRid();
    }

}
