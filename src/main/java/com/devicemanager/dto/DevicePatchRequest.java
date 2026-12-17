package com.devicemanager.dto;

import com.devicemanager.types.DeviceState;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DevicePatchRequest(
    @Size(max = 100) @Pattern(regexp = ".*\\S.*", message = "must not be blank") String name,
    @Size(max = 100) @Pattern(regexp = ".*\\S.*", message = "must not be blank") String brand,
    DeviceState state){
}
