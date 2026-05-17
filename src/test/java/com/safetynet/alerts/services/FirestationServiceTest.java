package com.safetynet.alerts.services;

import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.globalexceptions.DataNotLoadException;
import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.model.SafetyNet;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.views.ResidentsByStation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FirestationServiceTest {

    @Mock
    private SafetyNetAlertsDataLoad safetyNetAlertsDataLoad;

    @InjectMocks
    private FirestationService firestationService;

    private SafetyNet safetyNet;

    @BeforeEach
    void setUp() {
        safetyNet = new SafetyNet();
        safetyNet.setFirestations(new ArrayList<>());
        safetyNet.setPersons(new ArrayList<>());
        safetyNet.setMedicalrecords(new ArrayList<>());
        when(safetyNetAlertsDataLoad.getSafetyNet()).thenReturn(safetyNet);
    }

    @Test
    void addFireStation_shouldPersistAndReturnStation() {
        FireStation fireStation = new FireStation("1509 Culver St", 3);

        FireStation response = firestationService.addFireStation(fireStation, safetyNetAlertsDataLoad);

        assertEquals(fireStation, response);
        assertEquals(1, safetyNet.getFirestations().size());
        verify(safetyNetAlertsDataLoad).reloadFileData();
    }

    @Test
    void deleteFireStation_whenNotFound_shouldThrowDataNotFoundException() {
        FireStation request = new FireStation("unknown address", 9);

        assertThrows(DataNotFoundException.class, () -> firestationService.deleteFireStation(request, safetyNetAlertsDataLoad));
    }

    @Test
    void getResidentsByStation_shouldReturnAdultsChildrenAndResidents() {
        safetyNet.setFirestations(List.of(new FireStation("1509 Culver St", 1)));
        safetyNet.setPersons(List.of(
                new Person("John", "Boyd", "1509 Culver St", "Culver", 97451, "111", "john@email.com"),
                new Person("Child", "Boyd", "1509 Culver St", "Culver", 97451, "222", "child@email.com")
        ));
        safetyNet.setMedicalrecords(List.of(
                new MedicalRecord("John", "Boyd", "01/01/1980", new String[]{"aznol:100mg"}, new String[]{"none"}),
                new MedicalRecord("Child", "Boyd", "01/01/2020", new String[]{"aznol:50mg"}, new String[]{"none"})
        ));

        ResidentsByStation response = firestationService.getResidentsByStation(1, safetyNetAlertsDataLoad);

        assertEquals(1, response.getStationNumber());
        assertEquals(1, response.getNoOfAdults());
        assertEquals(1, response.getNoOfChildren());
        assertEquals(2, response.getPersons().size());
    }

    @Test
    void getResidentsByStation_whenStationMissing_shouldThrowDataNotLoadException() {
        safetyNet.setFirestations(List.of(new FireStation("1509 Culver St", 1)));

        assertThrows(DataNotLoadException.class, () -> firestationService.getResidentsByStation(9, safetyNetAlertsDataLoad));
    }

    @Test
    void updateFireStation_shouldReplaceExistingAndReloadTwice() {
        safetyNet.setFirestations(new ArrayList<>(List.of(new FireStation("1509 Culver St", 1))));
        FireStation updateRequest = new FireStation("1509 Culver St", 2);

        FireStation response = firestationService.updateFireStation(updateRequest, safetyNetAlertsDataLoad);

        assertEquals(updateRequest, response);
        assertEquals(1, safetyNet.getFirestations().size());
        assertEquals(2, safetyNet.getFirestations().get(0).getStation());
        verify(safetyNetAlertsDataLoad, times(2)).reloadFileData();
    }
}

