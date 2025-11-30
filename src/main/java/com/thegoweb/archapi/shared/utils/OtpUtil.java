package com.thegoweb.archapi.shared.utils;

import java.util.Random;

public class OtpUtil {

    private static final char[] OTP_CHARS = {'1', '2', '3', '4', '5', '6', '7', '8', '9'};
    private static final int OTP_LENGTH = 4;

    public static int generateOTP(boolean isTest){
        if (isTest) return 1234;

        Random rnd = new Random();

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < OTP_LENGTH; i++) {
            sb.append(OTP_CHARS[rnd.nextInt(OTP_CHARS.length)]);
        }

        return Integer.parseInt(sb.toString());
    }
}
