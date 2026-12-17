package com.devicemanager.service;

import com.devicemanager.dto.DevicePatchRequest;
import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;
import com.devicemanager.types.DeviceState;

import java.util.List;

public interface DeviceService {

    DeviceResponse createDevice(DeviceRequest request);

    DeviceResponse getDeviceById(Long id);

    List<DeviceResponse> getAllDevice();

    List<DeviceResponse> getDeviceByBrand(String brand);

    List<DeviceResponse> getDeviceByState(DeviceState state);

    DeviceResponse updateDevice(Long id, DeviceRequest request);

    DeviceResponse patchDevice(Long id, DevicePatchRequest request);

    void deleteDevice(Long id);
}
