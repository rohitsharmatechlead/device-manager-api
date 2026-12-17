package com.devicemanager.service.impl;

import com.devicemanager.domain.Device;
import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;
import com.devicemanager.exception.DeviceNotFoundException;
import com.devicemanager.repository.DeviceRepository;
import com.devicemanager.service.DeviceService;
import com.devicemanager.types.DeviceState;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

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
        return DeviceResponse.mapResponse(device);
    }

    @Override
    public DeviceResponse getDeviceById(Long id) {
        return repository.findById(id).map(DeviceResponse::mapResponse)
                .orElseThrow(() -> new DeviceNotFoundException(id));
    }

    @Override
    public List<DeviceResponse> getAllDevice() {
        return repository.findAll(Sort.by("id")).stream()
                .map(DeviceResponse::mapResponse)
                .toList();
    }

    @Override
    public List<DeviceResponse> getDeviceByBrand(String brand) {
        return repository.findDeviceByBrandIgnoreCase(brand.trim()).stream().map(DeviceResponse::mapResponse).toList();
    }

    @Override
    public List<DeviceResponse> getDeviceByState(DeviceState state) {
        return repository.findDeviceByState(state).stream().map(DeviceResponse::mapResponse).toList();
    }
}
