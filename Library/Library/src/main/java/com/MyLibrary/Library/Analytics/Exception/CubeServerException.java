package com.MyLibrary.Library.Analytics.Exception;

import org.springframework.stereotype.Component;


public class CubeServerException extends RuntimeException {
    public CubeServerException(String message) {
        super(message);
    }

    public CubeServerException(String message, Throwable cause) {
        super(message, cause);
    }
}