package com.safetynet.alerts.model;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter

public class FireStation {

    private String address;
    private int station;

    @Override
    public String toString() {
        return "firestations{" +
                "address='" + address + '\'' +
                ", station=" + station +
                '}';
    }
}
