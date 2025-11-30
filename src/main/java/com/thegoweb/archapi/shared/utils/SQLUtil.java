package com.thegoweb.archapi.shared.utils;

public class SQLUtil {

    public static String prepareQueryLimitString(int pageNumber, int recordLimit) {
        if (pageNumber != 0 && recordLimit != 0) {
            int offset = ((pageNumber > 0) ? (pageNumber - 1) : 0) * recordLimit;
            return " LIMIT " + offset + ", " + recordLimit;
        } else if (recordLimit != 0) {
            return " LIMIT " + recordLimit;
        }
        return "";
    }
}
