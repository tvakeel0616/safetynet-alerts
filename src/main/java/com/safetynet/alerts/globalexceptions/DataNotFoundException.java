package com.safetynet.alerts.globalexceptions;

public class DataNotFoundException extends RuntimeException{

    public DataNotFoundException (String message) {
        super(message);
    }
}
