package com.devicemanager.domain;

import com.devicemanager.exception.DeviceInUseStateException;
import com.devicemanager.types.DeviceState;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "devices")
@Getter
@NoArgsConstructor
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DeviceState state;

    @Column(name = "creation_time", nullable = false, updatable = false)
    private Instant creationTime;

    public Device(String name, String brand, DeviceState state) {
        this.name = name;
        this.brand = brand;
        this.state = state;
        this.creationTime = Instant.now();
    }

    public void update(String newName,  String newBrand, DeviceState newState) {
        boolean nameChanged = validateName(name, newName);
        boolean brandChanged = validateBrand(brand, newBrand);
        if(state == DeviceState.IN_USE && (nameChanged || brandChanged)){
            throw new DeviceInUseStateException("Name and Brand change is not allowed while device is in use state");
        }
        name = Objects.requireNonNullElse(newName, name);
        brand = Objects.requireNonNullElse(newBrand, brand);
        state = Objects.requireNonNullElse(newState, state);
    }

    private boolean validateBrand(String brand,  String newBrand) {
    return newBrand != null && !newBrand.equals(brand);
    }

    private boolean validateName(String name, String newName) {
    return newName != null &&!newName.equals(name);
    }

    public void validateState(){
        if(state == DeviceState.IN_USE){
            throw new DeviceInUseStateException("Deletion not possible while device is in use");
        }
    }
}
