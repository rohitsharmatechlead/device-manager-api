package com.devicemanager.service.impl;

import com.devicemanager.domain.Device;
import com.devicemanager.dto.DevicePatchRequest;
import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;
import com.devicemanager.exception.DeviceNotFoundException;
import com.devicemanager.repository.DeviceRepository;
import com.devicemanager.service.DeviceService;
import com.devicemanager.types.DeviceState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository repository;

    @Override
    @Transactional
    public DeviceResponse createDevice(DeviceRequest request) {
        log.info("Inside method createDevice");
        DeviceState state = request.state() != null ? request.state() : DeviceState.AVAILABLE;
        Device device = repository.save(new Device(request.name().trim(), request.brand().trim(), state));
        log.info("Device Created with id={} brand={} state={}", device.getId(), device.getBrand(), device.getState());
        return DeviceResponse.mapResponse(device);
    }

    @Override
    public DeviceResponse getDeviceById(Long id) {
        log.debug("Search device for id={}", id);
        return repository.findById(id).map(DeviceResponse::mapResponse).orElseThrow(() -> new DeviceNotFoundException(id));
    }

    @Override
    public List<DeviceResponse> getAllDevice() {
        log.debug("Inside method getAllDevice");
        return repository.findAll().stream().map(DeviceResponse::mapResponse).toList();
    }

    @Override
    public List<DeviceResponse> getDeviceByBrand(String brand) {
        log.debug("Search device for brand={}", brand);
        return repository.findDeviceByBrandIgnoreCase(brand.trim()).stream().map(DeviceResponse::mapResponse).toList();
    }

    @Override
    public List<DeviceResponse> getDeviceByState(DeviceState state) {
        log.debug("Search device with state={}", state);
        return repository.findDeviceByState(state).stream().map(DeviceResponse::mapResponse).toList();
    }

    @Override
    @Transactional
    public DeviceResponse updateDevice(Long id, DeviceRequest request) {
        Device device = findDeviceForUpdate(id);
        device.update(request.name().trim(), request.brand().trim(), request.state());
        log.info("Device updated for id={}", id);
        return DeviceResponse.mapResponse(device);
    }

    private Device findDeviceForUpdate(Long id) {
        return repository.findById(id).orElseThrow(() -> new DeviceNotFoundException(id));
    }

    @Override
    @Transactional
    public DeviceResponse patchDevice(Long id, DevicePatchRequest request) {
        Device device = findDeviceForUpdate(id);
        device.update(trimIfNotNull(request.name()), trimIfNotNull(request.brand()), request.state());
        log.info("Device partially updated for id={}", id);
        return DeviceResponse.mapResponse(device);
    }

    private String trimIfNotNull(String val) {
        return val == null ? null : val.trim();
    }

    @Override
    @Transactional
    public void deleteDevice(Long id) {
        Device device = findDeviceForUpdate(id);
        device.validateState();
        repository.delete(device);
        log.info("Device deleted with id={}", id);
    }
}
