package com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling;


public class LLMEmptyResponseException extends Exception{

    public LLMEmptyResponseException(String message){
            super(message);
    }
}
