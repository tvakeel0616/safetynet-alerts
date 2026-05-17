package com.safetynet.alerts.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.services.MedicalRecordService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MedicalRecordController.class)
class MedicalRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MedicalRecordService medicalRecordService;

    @MockitoBean
    private SafetyNetAlertsDataLoad safetyNetAlertData;


    @Test
    void getMedicalRecords() throws Exception {
        List<MedicalRecord> response = List.of(new MedicalRecord("Tarun", "Vakeel", "03/06/1984", new String[]{"aznol:350mg"}, new String[]{"none"}));
        when(medicalRecordService.getAllMedicalRecords(safetyNetAlertData)).thenReturn(response);

        mockMvc.perform(get("/medicalrecord"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    @Test
    void addMedicalRecord() throws Exception {

        MedicalRecord medicalRecord = new MedicalRecord("Tarun", "Vakeel", "03/06/1984", new String[]{"aznol:350mg", "hydrapermazol:100mg"}, new String[]{"none"});
        String record = objectMapper.writeValueAsString(medicalRecord);
        when(medicalRecordService.addMedicalRecord(any(MedicalRecord.class), eq(safetyNetAlertData))).thenReturn(medicalRecord);

        mockMvc.perform(post("/medicalrecord")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(record))
                .andExpect(status().isCreated())
                .andExpect(content().json(record));
    }

    @Test
    void updateMedicalRecord() throws Exception {

        MedicalRecord medicalRecord = new MedicalRecord("Tarun", "Vakeel", "03/06/1991", new String[]{"aznol:350mg", "hydrapermazol:100mg"}, new String[]{"none"});
        String record = objectMapper.writeValueAsString(medicalRecord);
        when(medicalRecordService.updateMedicalRecord(any(MedicalRecord.class), eq(safetyNetAlertData))).thenReturn(medicalRecord);

        mockMvc.perform(put("/medicalrecord")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(record))
                .andExpect(status().isOk())
                .andExpect(content().json(record));
    }

    @Test
    void deleteMedicalRecord() throws Exception {
        MedicalRecord medicalRecord = new MedicalRecord("Tarun", "Vakeel", "03/06/1991", new String[]{"aznol:350mg", "hydrapermazol:100mg"}, new String[]{"none"});
        String record = objectMapper.writeValueAsString(medicalRecord);
        when(medicalRecordService.deleteMedicalRecord(any(MedicalRecord.class), eq(safetyNetAlertData))).thenReturn(medicalRecord);

        mockMvc.perform(delete("/medicalrecord")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(record))
                .andExpect(status().isOk())
                .andExpect(content().json(record));
    }

    @Test
    void updateMedicalRecord_whenServiceThrowsDataNotFound_shouldReturnNotFound() throws Exception {
        MedicalRecord medicalRecord = new MedicalRecord("Unknown", "User", "03/06/1991", new String[]{"none"}, new String[]{"none"});
        String record = objectMapper.writeValueAsString(medicalRecord);
        when(medicalRecordService.updateMedicalRecord(any(MedicalRecord.class), eq(safetyNetAlertData)))
                .thenThrow(new DataNotFoundException("Medical Record not found"));

        mockMvc.perform(put("/medicalrecord")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(record))
                .andExpect(status().isNotFound());
    }
}