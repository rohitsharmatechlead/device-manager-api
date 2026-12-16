package com.devicemanager.dto;

import com.devicemanager.types.DeviceState;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

    public record DeviceRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 100) String brand,
            DeviceState state) {
    }
