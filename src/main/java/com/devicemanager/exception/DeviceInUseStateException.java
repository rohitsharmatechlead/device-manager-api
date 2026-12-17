package com.devicemanager.exception;

public class DeviceInUseStateException extends RuntimeException {
    public DeviceInUseStateException(String message) {
        super(message);
    }
}
