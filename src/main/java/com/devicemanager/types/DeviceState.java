package com.devicemanager.types;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum DeviceState {
    AVAILABLE,
    IN_USE,
    INACTIVE;

    @JsonCreator
    public static DeviceState handleCasing(String stateVal){
        return valueOf(stateVal.trim().toUpperCase().replace("-","_"));
    }
}
