package com.devicemanager.service.impl;

import com.devicemanager.domain.Device;
import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;
import com.devicemanager.repository.DeviceRepository;
import com.devicemanager.service.DeviceService;
import com.devicemanager.types.DeviceState;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository repository;

    @Override
    @Transactional
    public DeviceResponse createDevice(DeviceRequest request) {
        DeviceState state = request.state() != null ? request.state() : DeviceState.AVAILABLE;
        Device device = repository.save(new Device(request.name(), request.brand(), state));
        return DeviceResponse.from(device);
    }
}
