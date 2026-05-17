package com.safetynet.alerts.properties;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix="app.service")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppServiceProperties {

    private String safetyNetDataFilePath;

    @Override
    public String toString() {
        return "AppServiceProperties{" +
                "safetyNetDataFilePath='" + safetyNetDataFilePath + '\'' +
                '}';
    }

}
