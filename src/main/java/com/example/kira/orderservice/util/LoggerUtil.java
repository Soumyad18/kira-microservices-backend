package com.example.kira.orderservice.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoggerUtil {
	    private LoggerUtil() {}

	    private static class Holder {
	        private static final LoggerUtil INSTANCE = new LoggerUtil();
	    }

	    public static LoggerUtil getInstance() {
	        return Holder.INSTANCE;
	    }

	    public Logger getLogger(Class<?> clazz) {
	        return LogManager.getLogger(clazz);
	    }
	}



