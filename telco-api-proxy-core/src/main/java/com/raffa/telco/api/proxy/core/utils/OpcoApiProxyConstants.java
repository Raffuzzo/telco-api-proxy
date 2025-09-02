package com.raffa.telco.api.proxy.core.utils;

import java.time.format.DateTimeFormatter;

public interface OpcoApiProxyConstants {
	
    // Formatter per il timestamp ISO
    public static final DateTimeFormatter ISO_DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
	
    public enum HTTP_METHOD {
        GET, POST, PUT, DELETE, PATCH, OPTIONS, HEAD
    }
}
