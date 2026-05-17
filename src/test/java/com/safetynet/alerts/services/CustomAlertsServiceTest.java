package com.safetynet.alerts.services;

import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.model.SafetyNet;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.views.ChildAlert;
import com.safetynet.alerts.views.HouseHoldsByStation;
import com.safetynet.alerts.views.ResidentWithMedication;
import com.safetynet.alerts.views.ResidentsByAddress;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomAlertsServiceTest {

    @Mock
    private PersonService personService;

    @Mock
    private MedicalRecordService medicalRecordService;

    @Mock
    private SafetyNetAlertsDataLoad safetyNetAlertsDataLoad;

    @InjectMocks
    private CustomAlertsService customAlertsService;

    private SafetyNet safetyNet;

    @BeforeEach
    void setUp() {
        safetyNet = new SafetyNet();
        safetyNet.setPersons(new ArrayList<>());
        safetyNet.setMedicalrecords(new ArrayList<>());
        safetyNet.setFirestations(new ArrayList<>());
        when(safetyNetAlertsDataLoad.getSafetyNet()).thenReturn(safetyNet);
    }

    @Test
    void getChildrenByAddress_shouldSplitChildrenAndAdults() {
        safetyNet.setPersons(List.of(
                new Person("John", "Boyd", "1509 Culver St", "Culver", 97451, "111", "john@email.com"),
                new Person("Child", "Boyd", "1509 Culver St", "Culver", 97451, "222", "child@email.com")
        ));
        safetyNet.setMedicalrecords(List.of(
                new MedicalRecord("John", "Boyd", "01/01/1980", new String[]{"a"}, new String[]{"none"}),
                new MedicalRecord("Child", "Boyd", "01/01/2020", new String[]{"b"}, new String[]{"none"})
        ));

        ChildAlert response = customAlertsService.getChildrenByAddress("1509 Culver St", safetyNetAlertsDataLoad);

        assertEquals(1, response.getChildren().size());
        assertEquals("Child", response.getChildren().get(0).getFirstName());
        assertEquals(1, response.getHouseHoldMembers().size());
        assertEquals("John", response.getHouseHoldMembers().get(0).getFirstName());
    }

    @Test
    void getPhoneByStation_shouldReturnUniqueNumbers() {
        safetyNet.setFirestations(List.of(new FireStation("1509 Culver St", 1)));
        safetyNet.setPersons(List.of(
                new Person("John", "Boyd", "1509 Culver St", "Culver", 97451, "111-111", "john@email.com"),
                new Person("Jane", "Boyd", "1509 Culver St", "Culver", 97451, "111-111", "jane@email.com")
        ));

        Set<String> response = customAlertsService.getPhoneByStation(1, safetyNetAlertsDataLoad);

        assertEquals(1, response.size());
        assertEquals("111-111", response.iterator().next());
    }

    @Test
    void getFireStationByAddress_shouldBuildResidentMedicationDetails() {
        Person resident = new Person("John", "Boyd", "1509 Culver St", "Culver", 97451, "111", "john@email.com");
        MedicalRecord record = new MedicalRecord("John", "Boyd", "01/01/1980", new String[]{"aznol:100mg"}, new String[]{"none"});

        safetyNet.setFirestations(List.of(new FireStation("1509 Culver St", 3)));
        when(personService.getPersonsByAddress("1509 Culver St", safetyNetAlertsDataLoad)).thenReturn(List.of(resident));
        when(medicalRecordService.getMedicalRecordByName(safetyNetAlertsDataLoad, "John", "Boyd")).thenReturn(record);

        ResidentsByAddress response = customAlertsService.getFireStationByAddress("1509 Culver St", safetyNetAlertsDataLoad);

        assertEquals(3, response.getStationNumber());
        assertEquals(1, response.getResidentWithMedication().size());
        assertEquals("John", response.getResidentWithMedication().get(0).getFirstName());
        assertEquals("111", response.getResidentWithMedication().get(0).getPhoneNumber());
    }

    @Test
    void getHouseholdsByFireStation_shouldReturnGroupedResidents() {
        Person resident = new Person("John", "Boyd", "1509 Culver St", "Culver", 97451, "111", "john@email.com");
        MedicalRecord record = new MedicalRecord("John", "Boyd", "01/01/1980", new String[]{"aznol:100mg"}, new String[]{"none"});
        safetyNet.setFirestations(List.of(new FireStation("1509 Culver St", 1)));
        safetyNet.setPersons(List.of(resident));
        when(medicalRecordService.getMedicalRecordByName(eq(safetyNetAlertsDataLoad), anyString(), anyString())).thenReturn(record);

        List<HouseHoldsByStation> response = customAlertsService.getHouseholdsByFireStation(List.of(1), safetyNetAlertsDataLoad);

        assertEquals(1, response.size());
        assertEquals(1, response.get(0).getStationNumber());
        assertEquals("1509 Culver St", response.get(0).getHouseHoldsAddressGroupList().get(0).getAddress());
    }

    @Test
    void getHouseholdByLastName_shouldReturnPersonDetailsWithEmail() {
        Person person = new Person("John", "Boyd", "1509 Culver St", "Culver", 97451, "111", "john@email.com");
        MedicalRecord record = new MedicalRecord("John", "Boyd", "01/01/1980", new String[]{"aznol:100mg"}, new String[]{"none"});
        safetyNet.setPersons(List.of(person));
        when(medicalRecordService.getMedicalRecordByName(safetyNetAlertsDataLoad, "John", "Boyd")).thenReturn(record);

        List<ResidentWithMedication> response = customAlertsService.getHouseholdByLastName("Boyd", safetyNetAlertsDataLoad);

        assertEquals(1, response.size());
        assertEquals("john@email.com", response.get(0).getEmailAddress());
        assertEquals("1509 Culver St", response.get(0).getAddress());
    }
}

