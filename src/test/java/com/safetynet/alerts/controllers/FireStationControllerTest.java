package com.safetynet.alerts.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safetynet.alerts.globalexceptions.DataNotLoadException;
import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.services.FirestationService;
import com.safetynet.alerts.views.ResidentsByStation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FireStationController.class)
class FireStationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FirestationService firestationService;

    @MockitoBean
    private SafetyNetAlertsDataLoad safetyNetAlertData;

    @Test
    void getFireStations() throws Exception {
        List<FireStation> response = List.of(new FireStation("1509 Culver St", 3));
        when(firestationService.getAllFireStations(safetyNetAlertData)).thenReturn(response);

        mockMvc.perform(get("/firestation"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    @Test
    void addFireStation() throws Exception {
        FireStation firestation = new FireStation("1527 Woodhaven Drive", 10);
        String strFirestation = objectMapper.writeValueAsString(firestation);
        when(firestationService.addFireStation(any(FireStation.class), eq(safetyNetAlertData))).thenReturn(firestation);

        mockMvc.perform(post("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(strFirestation))
                .andExpect(status().isCreated())
                .andExpect(content().json(strFirestation));
    }

    @Test
    void updateFireStation() throws Exception {
        FireStation firestation = new FireStation("1527 Woodhaven Drive", 11);
        String strFirestation = objectMapper.writeValueAsString(firestation);
        when(firestationService.updateFireStation(any(FireStation.class), eq(safetyNetAlertData))).thenReturn(firestation);

        mockMvc.perform(put("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(strFirestation))
                .andExpect(status().isOk())
                .andExpect(content().json(strFirestation));
    }

    @Test
    void deleteFireStation() throws Exception {
        FireStation firestation = new FireStation("1527 Woodhaven Drive", 10);
        String strFirestation = objectMapper.writeValueAsString(firestation);
        when(firestationService.deleteFireStation(any(FireStation.class), eq(safetyNetAlertData))).thenReturn(firestation);

        mockMvc.perform(delete("/firestation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(strFirestation))
                .andExpect(status().isOk())
                .andExpect(content().json(strFirestation));
    }

    @Test
    void getResidentsByStation() throws Exception {
        ResidentsByStation residentsByStation = new ResidentsByStation(
                1,
                1,
                0,
                List.of(new Person("John", "Boyd", "1509 Culver St", "Culver", 97451, "841-874-6512", "john.boyd@email.com"))
        );

        when(firestationService.getResidentsByStation(1, safetyNetAlertData)).thenReturn(residentsByStation);

        mockMvc.perform(get("/firestation").param("stationNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationNumber").value(1))
                .andExpect(jsonPath("$.noOfAdults").value(1))
                .andExpect(jsonPath("$.noOfChildren").value(0))
                .andExpect(jsonPath("$.persons[0].firstName").value("John"));
    }

    @Test
    void getResidentsByStation_whenServiceThrowsDataNotLoad_shouldReturnInternalServerError() throws Exception {
        when(firestationService.getResidentsByStation(9, safetyNetAlertData))
                .thenThrow(new DataNotLoadException("Unable to retrieve Residents By Station 9"));

        mockMvc.perform(get("/firestation").param("stationNumber", "9"))
                .andExpect(status().isInternalServerError());
    }
}