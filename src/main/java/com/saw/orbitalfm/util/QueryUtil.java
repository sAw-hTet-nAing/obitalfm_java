package com.saw.orbitalfm.util;

public class QueryUtil {
    
    private QueryUtil() {
    }

    public static String normalizeSearch(String search) {
        return (search != null && !search.isEmpty()) ? search.toLowerCase().trim() : null;
    }
}
