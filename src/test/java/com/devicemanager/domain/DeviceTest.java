package com.devicemanager.domain;

import com.devicemanager.exception.DeviceInUseStateException;
import com.devicemanager.types.DeviceState;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

class DeviceTest {

    @Test
    void noChangeToCreationTimeOnUpdate() {
        Device device = new Device("Pixel 8", "Google", DeviceState.AVAILABLE);
        Instant created = device.getCreationTime();
        device.update("Pixel 9", "Alphabet", DeviceState.INACTIVE);
        assertThat(device.getCreationTime()).isEqualTo(created);
    }

    @Test
    void noNameChangeForInUseDevice() {
        Device device = new Device("Pixel 8", "Google", DeviceState.IN_USE);
        assertThatThrownBy(() -> device.update("Pixel 9", null, null)).isInstanceOf(DeviceInUseStateException.class);
        assertThat(device.getName()).isEqualTo("Pixel 8");
    }

    @Test
    void noBrandChangeForInUseDevice() {
        Device device = new Device("Pixel 8", "Google", DeviceState.IN_USE);
        assertThatThrownBy(() -> device.update(null, "Apple", null)).isInstanceOf(DeviceInUseStateException.class);
        assertThat(device.getBrand()).isEqualTo("Google");
    }

    @Test
    void noDeletionOfInUSeDevice() {
        Device device = new Device("Pixel 8", "Google", DeviceState.IN_USE);
        assertThatThrownBy(device::validateState).isInstanceOf(DeviceInUseStateException.class);
    }

    @Test
    void changeStateOfInUseDevice() {
        Device device = new Device("Pixel 8", "Google", DeviceState.IN_USE);
        assertThatCode(() -> device.update("Pixel 8", "Google", DeviceState.INACTIVE)).doesNotThrowAnyException();
        assertThat(device.getState()).isEqualTo(DeviceState.INACTIVE);
    }

    // The same rule seen from the other side: delete is allowed unless the device is in use.
    @Test
    void deleteAvailableAndInactiveDevice() {
        assertThatCode(new Device("Pixel 8", "Google", DeviceState.AVAILABLE)::validateState).doesNotThrowAnyException();
        assertThatCode(new Device("Pixel 8", "Google", DeviceState.INACTIVE)::validateState).doesNotThrowAnyException();
    }

    @Test
    void partialValueChangesForDevice() {
        Device device = new Device("Pixel 8", "Google", DeviceState.AVAILABLE);
        device.update("Pixel 9", null, null);
        assertThat(device.getName()).isEqualTo("Pixel 9");
        assertThat(device.getBrand()).isEqualTo("Google");
        assertThat(device.getState()).isEqualTo(DeviceState.AVAILABLE);
    }

    @Test
    void changeNameAndStateForDevice() {
        Device device = new Device("Pixel 8", "Google", DeviceState.IN_USE);
        assertThatThrownBy(() -> device.update("Pixel 9", null, DeviceState.AVAILABLE)).isInstanceOf(DeviceInUseStateException.class);
        assertThat(device.getState()).isEqualTo(DeviceState.IN_USE);
    }
}
