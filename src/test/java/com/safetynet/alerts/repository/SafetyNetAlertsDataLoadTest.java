package com.safetynet.alerts.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safetynet.alerts.globalexceptions.DataNotLoadException;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.model.SafetyNet;
import com.safetynet.alerts.properties.AppServiceProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SafetyNetAlertsDataLoadTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @TempDir
    Path tempDir;

    private Path dataFilePath;

    @BeforeEach
    void setUp() throws IOException {
        dataFilePath = tempDir.resolve("safetynet-data.json");
        String json = "{" +
                "\"persons\":[{\"firstName\":\"John\",\"lastName\":\"Boyd\",\"address\":\"1509 Culver St\",\"city\":\"Culver\",\"zip\":97451,\"phone\":\"111\",\"email\":\"john@email.com\"}]," +
                "\"firestations\":[{\"address\":\"1509 Culver St\",\"station\":3}]," +
                "\"medicalrecords\":[{\"firstName\":\"John\",\"lastName\":\"Boyd\",\"birthdate\":\"01/01/1980\",\"medications\":[\"aznol:100mg\"],\"allergies\":[\"none\"]}]" +
                "}";
        Files.writeString(dataFilePath, json);
    }

    @Test
    void constructor_shouldLoadSafetyNetDataFromConfiguredPath() {
        AppServiceProperties appServiceProperties = new AppServiceProperties(dataFilePath.toString());

        SafetyNetAlertsDataLoad repository = new SafetyNetAlertsDataLoad(appServiceProperties);

        assertNotNull(repository.getSafetyNet());
        assertEquals(1, repository.getSafetyNet().getPersons().size());
    }

    @Test
    void constructor_whenPathIsBlank_shouldThrowDataNotLoadException() {
        AppServiceProperties appServiceProperties = new AppServiceProperties(" ");

        assertThrows(DataNotLoadException.class, () -> new SafetyNetAlertsDataLoad(appServiceProperties));
    }

    @Test
    void reloadFileData_shouldPersistInMemoryChangesToFile() throws IOException {
        AppServiceProperties appServiceProperties = new AppServiceProperties(dataFilePath.toString());
        SafetyNetAlertsDataLoad repository = new SafetyNetAlertsDataLoad(appServiceProperties);

        repository.getSafetyNet().getPersons().add(
                new Person("Jane", "Boyd", "1509 Culver St", "Culver", 97451, "222", "jane@email.com")
        );
        repository.reloadFileData();

        SafetyNet persisted = OBJECT_MAPPER.readValue(dataFilePath.toFile(), SafetyNet.class);
        assertEquals(2, persisted.getPersons().size());
    }
}

