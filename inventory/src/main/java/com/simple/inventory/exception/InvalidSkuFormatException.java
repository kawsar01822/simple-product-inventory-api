package com.simple.inventory.exception;

public class InvalidSkuFormatException extends RuntimeException{
    public InvalidSkuFormatException(String message) {
        super(message);
    }
}
