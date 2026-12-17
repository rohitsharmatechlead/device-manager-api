package com.devicemanager.service;

import com.devicemanager.domain.Device;
import com.devicemanager.dto.DevicePatchRequest;
import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;
import com.devicemanager.exception.DeviceInUseStateException;
import com.devicemanager.exception.DeviceNotFoundException;
import com.devicemanager.repository.DeviceRepository;
import com.devicemanager.service.impl.DeviceServiceImpl;
import com.devicemanager.types.DeviceState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceServiceImplTest {

    @Mock
    private DeviceRepository repository;

    @InjectMocks
    private DeviceServiceImpl service;

    @Test
    void defaultStateToAvailableIfNotProvided() {
        when(repository.save(any(Device.class))).thenAnswer(call -> call.getArgument(0));
        DeviceResponse defaultResp = service.createDevice(new DeviceRequest("Pixel 8", "Google", null));
        DeviceResponse requestedResp = service.createDevice(new DeviceRequest("Pixel 8", "Google", DeviceState.INACTIVE));

        assertThat(defaultResp.state()).isEqualTo(DeviceState.AVAILABLE);
        assertThat(defaultResp.creationTime()).isNotNull();
        assertThat(requestedResp.state()).isEqualTo(DeviceState.INACTIVE);
    }

    @Test
    void deviceNotFoundTest() {
        when(repository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getDeviceById(1L)).isInstanceOf(DeviceNotFoundException.class);
        assertThatThrownBy(() -> service.updateDevice(1L, new DeviceRequest("a", "b", null))).isInstanceOf(DeviceNotFoundException.class);
        assertThatThrownBy(() -> service.patchDevice(1L, new DevicePatchRequest(null, null, null))).isInstanceOf(DeviceNotFoundException.class);
        assertThatThrownBy(() -> service.deleteDevice(1L)).isInstanceOf(DeviceNotFoundException.class);
    }

    @Test
    void findByMultipleParams() {
        Device device = new Device("Pixel 8", "Google", DeviceState.IN_USE);
        when(repository.findAll()).thenReturn(List.of(device));
        when(repository.findDeviceByBrandIgnoreCase("Google")).thenReturn(List.of(device));
        when(repository.findDeviceByState(DeviceState.IN_USE)).thenReturn(List.of(device));

        assertThat(service.getAllDevice()).extracting(DeviceResponse::name).containsExactly("Pixel 8");
        assertThat(service.getDeviceByBrand("  Google ")).extracting(DeviceResponse::name).containsExactly("Pixel 8");
        assertThat(service.getDeviceByState(DeviceState.IN_USE)).extracting(DeviceResponse::name).containsExactly("Pixel 8");
    }

    @Test
    void deleteTheDeviceWithDifferentState() {
        Device availableDevice = new Device("Pixel 8", "Google", DeviceState.AVAILABLE);
        Device deviceInUse = new Device("Pixel 7", "Google", DeviceState.IN_USE);
        when(repository.findById(1L)).thenReturn(Optional.of(availableDevice));
        when(repository.findById(2L)).thenReturn(Optional.of(deviceInUse));
        service.deleteDevice(1L);

        assertThatThrownBy(() -> service.deleteDevice(2L)).isInstanceOf(DeviceInUseStateException.class);
        verify(repository).delete(availableDevice);
        verify(repository, never()).delete(deviceInUse);
    }
}
