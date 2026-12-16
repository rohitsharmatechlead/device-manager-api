package com.devicemanager.dto;

import com.devicemanager.domain.Device;
import com.devicemanager.types.DeviceState;

import java.time.Instant;

public record DeviceResponse(Long id, String name, String brand, DeviceState state, Instant creationTime) {

    public static DeviceResponse mapResponse(Device device) {
        return new DeviceResponse(
                device.getId(),
                device.getName(),
                device.getBrand(),
                device.getState(),
                device.getCreationTime());
    }
}
