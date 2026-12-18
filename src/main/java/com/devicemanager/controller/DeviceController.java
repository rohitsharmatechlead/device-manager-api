package com.devicemanager.controller;

import com.devicemanager.dto.DevicePatchRequest;
import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;
import com.devicemanager.exception.InvalidDeviceStateException;
import com.devicemanager.service.DeviceService;
import com.devicemanager.types.DeviceState;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Device Manager")
public class DeviceController {

    private final DeviceService service;

    @PostMapping
    @Operation(summary = "Create a Device")
    @ApiResponse(responseCode = "201", description = "Device Created")
    @ApiResponse(responseCode = "400", description = "Bad Request")
    public ResponseEntity<DeviceResponse> create(@Valid @RequestBody DeviceRequest request) {
        DeviceResponse response = service.createDevice(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Search a Device by id")
    @ApiResponse(responseCode = "200", description = "Device found")
    @ApiResponse(responseCode = "404", description = "Device not found")
    public ResponseEntity<DeviceResponse> getDeviceById(@PathVariable Long id) {
        DeviceResponse response = service.getDeviceById(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    @Operation(summary = "Get All Device Records")
    @ApiResponse(responseCode = "200")
    public ResponseEntity<List<DeviceResponse>> getAll() {
        List<DeviceResponse> response = service.getAllDevice();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/brand/{brand}")
    @Operation(summary = "Search a Device by Brand")
    @ApiResponse(responseCode = "200", description = "Search by Brand successful")
    @ApiResponse(responseCode = "400", description = "Brand is passed as Blank")
    public ResponseEntity<List<DeviceResponse>> getDeviceByBrand(@PathVariable @NotBlank String brand) {
        List<DeviceResponse> responses = service.getDeviceByBrand(brand);
        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }


    @GetMapping("/state/{state}")
    @Operation(summary = "Search a Device by its State")
    @ApiResponse(responseCode = "200", description = "Search by State successful")
    @ApiResponse(responseCode = "404", description = "State is passed as Blank")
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
    @Operation(summary = "Update a Device using id")
    @ApiResponse(responseCode = "200", description = "Device successfully updated")
    @ApiResponse(responseCode = "400", description = "Bad request")
    @ApiResponse(responseCode = "404", description = "Device not found")
    @ApiResponse(responseCode = "409", description = "Update not permitted as device is in use")
    ResponseEntity<DeviceResponse> updateDevice(@PathVariable Long id, @Valid @RequestBody DeviceRequest request) {
        DeviceResponse response = service.updateDevice(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a Device by id")
    @ApiResponse(responseCode = "200", description = "Device successfully updated")
    @ApiResponse(responseCode = "400", description = "Bad request")
    @ApiResponse(responseCode = "404", description = "Device not found")
    @ApiResponse(responseCode = "409", description = "Update not permitted as device is in use")
    ResponseEntity<DeviceResponse> partialUpdate(@PathVariable Long id, @Valid @RequestBody DevicePatchRequest request) {
        DeviceResponse response = service.patchDevice(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a Device by id")
    @ApiResponse(responseCode = "204", description = "Device deleted successfully")
    @ApiResponse(responseCode = "404", description = "Device not found")
    @ApiResponse(responseCode = "409", description = "Deletion not permitted as Device is in use")
    ResponseEntity<String> deleteDevice(@PathVariable Long id) {
        service.deleteDevice(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}