package com.offerdesk.offer_desk.common;

import java.util.Locale;

// Central text normalization for values that are always stored in uppercase.
public final class TextNormalizer {

    private TextNormalizer() {}

    public static String upper(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
