package com.devicemanager.exception;

public class InvalidDeviceStateException extends RuntimeException {
    public InvalidDeviceStateException(String state)
    {
        super("Invalid State: " + state);
    }
}
