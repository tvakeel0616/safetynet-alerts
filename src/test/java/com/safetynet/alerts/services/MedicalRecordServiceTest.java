package com.safetynet.alerts.services;

import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.SafetyNet;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicalRecordServiceTest {

    @Mock
    private SafetyNetAlertsDataLoad safetyNetAlertsDataLoad;

    @InjectMocks
    private MedicalRecordService medicalRecordService;

    private SafetyNet safetyNet;

    @BeforeEach
    void setUp() {
        safetyNet = new SafetyNet();
        safetyNet.setMedicalrecords(new ArrayList<>());
        safetyNet.setPersons(new ArrayList<>());
        safetyNet.setFirestations(new ArrayList<>());
        when(safetyNetAlertsDataLoad.getSafetyNet()).thenReturn(safetyNet);
    }

    @Test
    void addMedicalRecord_shouldPersistAndReturnRecord() {
        MedicalRecord medicalRecord = new MedicalRecord("John", "Boyd", "01/01/1980", new String[]{"aznol:100mg"}, new String[]{"none"});

        MedicalRecord response = medicalRecordService.addMedicalRecord(medicalRecord, safetyNetAlertsDataLoad);

        assertEquals(medicalRecord, response);
        assertEquals(1, safetyNet.getMedicalrecords().size());
        verify(safetyNetAlertsDataLoad).reloadFileData();
    }

    @Test
    void updateMedicalRecord_shouldReplaceExistingAndReloadTwice() {
        safetyNet.setMedicalrecords(new ArrayList<>(List.of(
                new MedicalRecord("John", "Boyd", "01/01/1980", new String[]{"old"}, new String[]{"none"})
        )));

        MedicalRecord updateRequest = new MedicalRecord("John", "Boyd", "01/01/1981", new String[]{"new"}, new String[]{"pollen"});

        MedicalRecord response = medicalRecordService.updateMedicalRecord(updateRequest, safetyNetAlertsDataLoad);

        assertEquals(updateRequest, response);
        assertEquals(1, safetyNet.getMedicalrecords().size());
        assertEquals("01/01/1981", safetyNet.getMedicalrecords().get(0).getBirthdate());
        verify(safetyNetAlertsDataLoad, times(2)).reloadFileData();
    }

    @Test
    void deleteMedicalRecord_whenNotFound_shouldThrowDataNotFoundException() {
        MedicalRecord request = new MedicalRecord("Unknown", "User", "01/01/1980", new String[]{"none"}, new String[]{"none"});

        assertThrows(DataNotFoundException.class, () -> medicalRecordService.deleteMedicalRecord(request, safetyNetAlertsDataLoad));
    }

    @Test
    void getMedicalRecordByName_whenPresent_shouldReturnRecord() {
        MedicalRecord medicalRecord = new MedicalRecord("John", "Boyd", "01/01/1980", new String[]{"aznol:100mg"}, new String[]{"none"});
        safetyNet.setMedicalrecords(List.of(medicalRecord));

        MedicalRecord response = medicalRecordService.getMedicalRecordByName(safetyNetAlertsDataLoad, "John", "Boyd");

        assertEquals(medicalRecord, response);
    }

    @Test
    void getMedicalRecordByName_whenMissing_shouldReturnNull() {
        safetyNet.setMedicalrecords(List.of(new MedicalRecord("John", "Boyd", "01/01/1980", new String[]{"aznol:100mg"}, new String[]{"none"})));

        MedicalRecord response = medicalRecordService.getMedicalRecordByName(safetyNetAlertsDataLoad, "Jane", "Doe");

        assertNull(response);
    }
}

