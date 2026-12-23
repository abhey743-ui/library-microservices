package com.MyLibrary.Library.Analytics.Exception;

import org.springframework.stereotype.Component;


public class CubeQueryException extends RuntimeException {
    public CubeQueryException(String message) {
        super(message);
    }
}