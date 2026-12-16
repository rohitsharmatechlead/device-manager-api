package com.devicemanager.service;

import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;

public interface DeviceService {

    DeviceResponse createDevice(DeviceRequest request);
}
