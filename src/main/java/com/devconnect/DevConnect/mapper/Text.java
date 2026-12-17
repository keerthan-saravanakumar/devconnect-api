package com.devconnect.DevConnect.mapper;

final class Text {

    private Text() {}

    /** Optional text fields are stored as null rather than as an empty string. */
    static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
