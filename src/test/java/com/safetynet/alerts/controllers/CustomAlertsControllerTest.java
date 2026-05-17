package com.safetynet.alerts.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safetynet.alerts.globalexceptions.DataNotLoadException;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.services.CustomAlertsService;
import com.safetynet.alerts.views.Adult;
import com.safetynet.alerts.views.Child;
import com.safetynet.alerts.views.ChildAlert;
import com.safetynet.alerts.views.HouseHoldsAddressGroup;
import com.safetynet.alerts.views.HouseHoldsByStation;
import com.safetynet.alerts.views.ResidentWithMedication;
import com.safetynet.alerts.views.ResidentsByAddress;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomAlertsController.class)
class CustomAlertsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomAlertsService customAlertsService;

    @MockitoBean
    private SafetyNetAlertsDataLoad safetyNetAlertData;

    @Test
    void getChildrenByAddress_shouldReturnChildAlertPayload() throws Exception {
        ChildAlert response = new ChildAlert(
                List.of(new Child("Child", "Boyd")),
                List.of(new Adult("John", "Boyd"))
        );
        when(customAlertsService.getChildrenByAddress("1509 Culver St", safetyNetAlertData)).thenReturn(response);

        mockMvc.perform(get("/childAlert").param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    @Test
    void getPhoneByStation_shouldReturnPhoneNumbers() throws Exception {
        Set<String> response = new LinkedHashSet<>(List.of("111-111", "222-222"));
        when(customAlertsService.getPhoneByStation(1, safetyNetAlertData)).thenReturn(response);

        mockMvc.perform(get("/phoneAlert").param("stationNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    @Test
    void getEmailByCity_shouldReturnEmails() throws Exception {
        Set<String> response = new LinkedHashSet<>(List.of("john@email.com", "jane@email.com"));
        when(customAlertsService.getEmailByCity("Culver", safetyNetAlertData)).thenReturn(response);

        mockMvc.perform(get("/communityEmail").param("city", "Culver"))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)));
    }

    @Test
    void getFireStationByAddress_shouldReturnResidentsByAddress() throws Exception {
        ResidentWithMedication resident = new ResidentWithMedication("John", "Boyd", 40, null, null, "111", new String[]{"aznol:100mg"}, new String[]{"none"});
        ResidentsByAddress response = new ResidentsByAddress(3, List.of(resident));
        when(customAlertsService.getFireStationByAddress("1509 Culver St", safetyNetAlertData)).thenReturn(response);

        mockMvc.perform(get("/fire").param("address", "1509 Culver St"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationNumber").value(3))
                .andExpect(jsonPath("$.residentWithMedication[0].firstName").value("John"));
    }

    @Test
    void getHouseholdsByFireStation_shouldReturnHouseholds() throws Exception {
        ResidentWithMedication resident = new ResidentWithMedication("John", "Boyd", 40, null, null, "111", new String[]{"aznol:100mg"}, new String[]{"none"});
        HouseHoldsAddressGroup addressGroup = new HouseHoldsAddressGroup("1509 Culver St", List.of(resident));
        List<HouseHoldsByStation> response = List.of(new HouseHoldsByStation(1, List.of(addressGroup)));
        when(customAlertsService.getHouseholdsByFireStation(anyList(), eq(safetyNetAlertData))).thenReturn(response);

        mockMvc.perform(get("/flood/stations").param("stations", "1,2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stationNumber").value(1))
                .andExpect(jsonPath("$[0].houseHoldsAddressGroupList[0].address").value("1509 Culver St"));
    }

    @Test
    void getHouseholdByLastName_shouldReturnResidents() throws Exception {
        ResidentWithMedication resident = new ResidentWithMedication("John", "Boyd", 40, "1509 Culver St", "john@email.com", null, new String[]{"aznol:100mg"}, new String[]{"none"});
        List<ResidentWithMedication> response = List.of(resident);
        when(customAlertsService.getHouseholdByLastName("Boyd", safetyNetAlertData)).thenReturn(response);

        mockMvc.perform(get("/personInfoLastName/Boyd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].emailAddress").value("john@email.com"));
    }

    @Test
    void getPhoneByStation_whenServiceThrowsDataNotLoad_shouldReturnInternalServerError() throws Exception {
        when(customAlertsService.getPhoneByStation(9, safetyNetAlertData))
                .thenThrow(new DataNotLoadException("Unable to retrieve Phone numbers By Station 9"));

        mockMvc.perform(get("/phoneAlert").param("stationNumber", "9"))
                .andExpect(status().isInternalServerError());
    }
}

