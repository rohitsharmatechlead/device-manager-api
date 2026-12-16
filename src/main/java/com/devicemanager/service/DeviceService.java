package com.devicemanager.service;

import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;

import java.util.List;

public interface DeviceService {

    DeviceResponse createDevice(DeviceRequest request);

    DeviceResponse getDeviceById(Long id);

    List<DeviceResponse> getAllDevice();
}
