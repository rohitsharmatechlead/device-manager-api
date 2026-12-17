package com.devicemanager.controller;

import com.devicemanager.dto.DevicePatchRequest;
import com.devicemanager.dto.DeviceRequest;
import com.devicemanager.dto.DeviceResponse;
import com.devicemanager.exception.DeviceInUseStateException;
import com.devicemanager.exception.DeviceNotFoundException;
import com.devicemanager.service.DeviceService;
import com.devicemanager.types.DeviceState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeviceController.class)
class DeviceControllerTest {

    private static final String BASE_URL = "/api/v1/devices";
    private static final DeviceResponse DEVICE =
            new DeviceResponse(1L, "Pixel 8", "Google", DeviceState.AVAILABLE, Instant.parse("2025-01-01T10:00:00Z"));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceService service;

    @Test
    void createDeviceReturns201() throws Exception {
        when(service.createDevice(any(DeviceRequest.class))).thenReturn(DEVICE);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Pixel 8", "brand": "Google"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Pixel 8"))
                .andExpect(jsonPath("$.state").value("AVAILABLE"))
                .andExpect(jsonPath("$.creationTime").value("2025-01-01T10:00:00Z"));
    }

    @Test
    void createDeviceWithInvalidInput() throws Exception {
        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": " "}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.brand").exists());

        verifyNoInteractions(service);
    }

    @Test
    void createDeviceWithCreationTimePayload() throws Exception {
        String body = """
                {"name": "Pixel 8", "brand": "Google", "creationTime": "2020-01-01T00:00:00Z"}""";

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Unknown property : creationTime"));
        mockMvc.perform(put(BASE_URL + "/1").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void findDeviceByIdReturns404() throws Exception {
        when(service.getDeviceById(1L)).thenThrow(new DeviceNotFoundException(1L));

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invokeIncorrectAPIUrlForBadRequest() throws Exception {
        mockMvc.perform(get(BASE_URL + "/abc")).andExpect(status().isBadRequest());
        mockMvc.perform(get(BASE_URL + "/state/BROKEN")).andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void changeInUseDeviceReturns409() throws Exception {
        when(service.updateDevice(eq(1L), any(DeviceRequest.class))).thenThrow(new DeviceInUseStateException("in use"));
        when(service.patchDevice(eq(1L), any(DevicePatchRequest.class))).thenThrow(new DeviceInUseStateException("in use"));

        mockMvc.perform(put(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Pixel 9", "brand": "Google", "state": "IN_USE"}"""))
                .andExpect(status().isConflict());
        mockMvc.perform(patch(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"brand": "Apple"}"""))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteInUseDeviceReturns409() throws Exception {
        doThrow(new DeviceInUseStateException("in use")).when(service).deleteDevice(1L);

        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deleteDeviceReturns204() throws Exception {
        doNothing().when(service).deleteDevice(1L);

        mockMvc.perform(delete(BASE_URL + "/1")).andExpect(status().isNoContent());
    }

    @Test
    void findDeviceByIdReturns200() throws Exception {
        when(service.getDeviceById(1L)).thenReturn(DEVICE);

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Pixel 8"))
                .andExpect(jsonPath("$.brand").value("Google"));
    }

    @Test
    void updateDeviceWithFullAndPartialDetails() throws Exception {
        when(service.updateDevice(eq(1L), any(DeviceRequest.class))).thenReturn(DEVICE);
        when(service.patchDevice(eq(1L), any(DevicePatchRequest.class))).thenReturn(DEVICE);

        mockMvc.perform(put(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Pixel 8", "brand": "Google", "state": "AVAILABLE"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pixel 8"));
        mockMvc.perform(patch(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"state": "AVAILABLE"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("AVAILABLE"));
    }

    @Test
    void updateDeviceWithInvalidNameValue() throws Exception {
        mockMvc.perform(patch(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "   "}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verifyNoInteractions(service);
    }

    @Test
    void invalidAPIUrlWithNoBrand() throws Exception {
        mockMvc.perform(get(BASE_URL + "/brand/{brand}", " "))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
