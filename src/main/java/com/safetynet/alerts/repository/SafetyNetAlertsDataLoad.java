package com.safetynet.alerts.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.safetynet.alerts.globalexceptions.DataNotLoadException;
import com.safetynet.alerts.model.SafetyNet;
import com.safetynet.alerts.properties.AppServiceProperties;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.io.File;
import java.io.IOException;

@Repository
@Getter
@Slf4j
public class SafetyNetAlertsDataLoad {

    private final AppServiceProperties appServiceProperties;
    private final SafetyNet safetyNet;
    private final ObjectMapper objMap;

    public SafetyNetAlertsDataLoad(AppServiceProperties appServiceProperties) {
        this.appServiceProperties = appServiceProperties;
        this.objMap = new ObjectMapper();
        String dataFilePath = appServiceProperties.getSafetyNetDataFilePath();

        if (dataFilePath == null || dataFilePath.isBlank()) {
            throw new DataNotLoadException("Property app.service.safetyNetDataFilePath is not configured");
        }

        log.info("[SafetyNetAlertsDataLoad Constructor] Inside SafetyNetAlertsDataLoad {}", dataFilePath);

        try {
            safetyNet = objMap.readValue(new File(dataFilePath), SafetyNet.class);
            log.info("[SafetyNetAlertsDataLoad Constructor] Loaded the Safety Net Data to POJO's...");
        } catch (IOException e) {
            throw new DataNotLoadException("Unable to load the SafetyNetAlertsDataLoad Data");
        }
    }

    public void reloadFileData() {
        try {
            objMap.writeValue(new File(appServiceProperties.getSafetyNetDataFilePath()), safetyNet);
        } catch (IOException e) {
            throw new DataNotLoadException("Unable to reload the SafetyNetAlertsDataLoad Data");
        }
    }
}
