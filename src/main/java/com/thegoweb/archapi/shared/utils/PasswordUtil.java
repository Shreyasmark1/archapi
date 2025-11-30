package com.thegoweb.archapi.shared.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordUtil {

    private static final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    public static String hash(String value){
        return bcrypt.encode(value);
    }

    public static boolean compare(String value, String hash){
        return bcrypt.matches(value, hash);
    }

    public static BCryptPasswordEncoder getEncoder(){
        return bcrypt;
    }

}
