package com.safetynet.alerts.services;

import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.model.Person;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @Mock
    private SafetyNetAlertsDataLoad safetyNetAlertsDataLoad;

    @InjectMocks
    private PersonService personService;

    private SafetyNet safetyNet;

    @BeforeEach
    void setUp() {
        safetyNet = new SafetyNet();
        safetyNet.setPersons(new ArrayList<>());
        safetyNet.setFirestations(new ArrayList<>());
        safetyNet.setMedicalrecords(new ArrayList<>());
        when(safetyNetAlertsDataLoad.getSafetyNet()).thenReturn(safetyNet);
    }

    @Test
    void getAllPersons_shouldReturnAllPersons() {
        List<Person> persons = List.of(new Person("Tarun", "Vakeel", "1509 Culver St", "Culver", 97451, "841-874-6512", "tarun.vakeel@email.com"));
        safetyNet.setPersons(persons);

        List<Person> response = personService.getAllPersons(safetyNetAlertsDataLoad);

        assertEquals(persons, response);
    }

    @Test
    void addPerson_shouldPersistAndReturnPerson() {
        Person person = new Person("Tarun", "Vakeel", "1509 Culver St", "Culver", 97451, "841-874-6512", "tarun.vakeel@email.com");

        Person response = personService.addPerson(person, safetyNetAlertsDataLoad);

        assertEquals(person, response);
        assertEquals(1, safetyNet.getPersons().size());
        verify(safetyNetAlertsDataLoad).reloadFileData();
    }

    @Test
    void updatePerson_shouldReplaceExistingAndReloadTwice() {
        safetyNet.setPersons(new ArrayList<>(List.of(
                new Person("Tarun", "Vakeel", "1509 Culver St", "Culver", 97451, "841-874-6512", "old@email.com")
        )));

        Person person = new Person("Tarun", "Vakeel", "1509 Culver St", "Culver", 97451, "841-874-6512", "new@email.com");

        Person response = personService.updatePerson(person, safetyNetAlertsDataLoad);

        assertEquals(person, response);
        assertEquals(1, safetyNet.getPersons().size());
        assertEquals("new@email.com", safetyNet.getPersons().get(0).getEmail());
        verify(safetyNetAlertsDataLoad, times(2)).reloadFileData();
    }

    @Test
    void deletePerson_whenNotFound_shouldThrowDataNotFoundException() {
        Person person = new Person("Unknown", "User", "1509 Culver St", "Culver", 97451, "841-874-6512", "unknown@email.com");

        assertThrows(DataNotFoundException.class, () -> personService.deletePerson(person, safetyNetAlertsDataLoad));
    }

    @Test
    void getPersonsByAddress_shouldReturnMatchingPersons() {
        safetyNet.setPersons(List.of(
                new Person("Tarun", "Vakeel", "1509 Culver St", "Culver", 97451, "841-874-6512", "tarun@email.com"),
                new Person("John", "Boyd", "29 15th St", "Culver", 97451, "222-333", "john@email.com")
        ));

        List<Person> response = personService.getPersonsByAddress("1509 Culver St", safetyNetAlertsDataLoad);

        assertEquals(1, response.size());
        assertEquals("Tarun", response.get(0).getFirstName());
    }
}