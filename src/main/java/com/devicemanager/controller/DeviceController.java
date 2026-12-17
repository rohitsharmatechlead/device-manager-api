package com.devicemanager.controller;

import com.devicemanager.dto.DevicePatchRequest;
import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;
import com.devicemanager.exception.InvalidDeviceStateException;
import com.devicemanager.service.DeviceService;
import com.devicemanager.types.DeviceState;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService service;

    @PostMapping
    public ResponseEntity<DeviceResponse> create(@Valid @RequestBody DeviceRequest request) {
        DeviceResponse response = service.createDevice(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeviceResponse> getDeviceById(@PathVariable Long id) {
        DeviceResponse response = service.getDeviceById(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    public ResponseEntity<List<DeviceResponse>> getAll() {
        List<DeviceResponse> response = service.getAllDevice();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("brand/{brand}")
    public ResponseEntity<List<DeviceResponse>> getDeviceByBrand(@PathVariable @NotBlank String brand) {
        List<DeviceResponse> responses = service.getDeviceByBrand(brand);
        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }

    @GetMapping("state/{state}")
    public ResponseEntity<List<DeviceResponse>> getDeviceByState(@PathVariable @NotBlank String state) {
        String searchedStr = state.trim().toUpperCase().replace("-",
                "_");
        List<DeviceState> matches = Arrays.stream(DeviceState.values())
                .filter(s -> s.name().equals(searchedStr))
                .toList();
        if (matches.size() != 1) {
            throw new InvalidDeviceStateException(state);
        }
        List<DeviceResponse> responses = service.getDeviceByState(matches.getFirst());
        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }

    @PutMapping("/{id}")
    ResponseEntity<DeviceResponse> updateDevice(@PathVariable Long id, @Valid @RequestBody DeviceRequest request) {
        DeviceResponse response = service.updateDevice(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/{id}")
    ResponseEntity<DeviceResponse> partialUpdate(@PathVariable Long id, @Valid @RequestBody DevicePatchRequest request) {
        DeviceResponse response = service.patchDevice(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<String> deleteDevice(@PathVariable Long id) {
        service.deleteDevice(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}