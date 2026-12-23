package com.MyLibrary.Library.ExceptionHandling.CustomExceptionHandling;

public class LLMRequestRejectedException extends Exception{
    public LLMRequestRejectedException(String message){
             super(message);
    }
}
