package com.safetynet.alerts.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.services.PersonService;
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

@WebMvcTest(PersonController.class)
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PersonService personService;

    @MockitoBean
    private SafetyNetAlertsDataLoad safetyNetAlertData;

    @Test
    void getPersons() throws Exception {
        List<Person> response = List.of(new Person("Tarun", "Vakeel", "1509 Culver St", "Culver", 97451, "841-874-6512", "tarun.vakeel@email.com"));
        when(personService.getAllPersons(safetyNetAlertData)).thenReturn(response);

        mockMvc.perform(get("/person"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    @Test
    void addPerson() throws Exception {
        Person person = new Person("Tarun", "Vakeel", "1509 Culver St", "Culver", 97451, "841-874-6512", "tarun.vakeel@email.com");
        String prsn = objectMapper.writeValueAsString(person);
        when(personService.addPerson(any(Person.class), eq(safetyNetAlertData))).thenReturn(person);

        mockMvc.perform(post("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(prsn))
                .andExpect(status().isCreated())
                .andExpect(content().json(prsn));
    }

    @Test
    void updatePerson() throws Exception {
        Person person = new Person("Tarun", "Vakeel", "1509 Culver St", "Culver", 97451, "841-874-6512", "tarun.vakeel@gmail.com");
        String prsn = objectMapper.writeValueAsString(person);
        when(personService.updatePerson(any(Person.class), eq(safetyNetAlertData))).thenReturn(person);

        mockMvc.perform(put("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(prsn))
                .andExpect(status().isOk())
                .andExpect(content().json(prsn));
    }

    @Test
    void deletePerson() throws Exception {
        Person person = new Person("Tarun", "Vakeel", "1509 Culver St", "Culver", 97451, "841-874-6512", "tarun.vakeel@gmail.com");
        String prsn = objectMapper.writeValueAsString(person);
        when(personService.deletePerson(any(Person.class), eq(safetyNetAlertData))).thenReturn(person);

        mockMvc.perform(delete("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(prsn))
                .andExpect(status().isOk())
                .andExpect(content().json(prsn));
    }

    @Test
    void updatePerson_whenServiceThrowsDataNotFound_shouldReturnNotFound() throws Exception {
        Person person = new Person("Unknown", "User", "1509 Culver St", "Culver", 97451, "841-874-6512", "unknown.user@email.com");
        String prsn = objectMapper.writeValueAsString(person);
        when(personService.updatePerson(any(Person.class), eq(safetyNetAlertData)))
                .thenThrow(new DataNotFoundException("Person not found"));

        mockMvc.perform(put("/person")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(prsn))
                .andExpect(status().isNotFound());
    }
}