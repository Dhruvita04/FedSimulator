package com.example.billdesk.utils;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class QueryStringUtil {

   
    public static Map<String, String> parse(String queryString) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String pair : queryString.split("&")) {
            int idx = pair.indexOf('=');
            if (idx < 0) continue;
            String key = pair.substring(0, idx);
            String value = pair.substring(idx + 1);
            map.put(key.trim(), value);
        }
        return map;
    }
}