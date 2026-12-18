package com.devicemanager.repository;

import com.devicemanager.domain.Device;
import com.devicemanager.types.DeviceState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    List<Device> findDeviceByBrandIgnoreCase(String brand);

    List<Device> findDeviceByState(DeviceState state);
}
