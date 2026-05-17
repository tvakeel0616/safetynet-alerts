package com.safetynet.alerts.globalexceptions;

public class DataNotLoadException extends RuntimeException{

    public DataNotLoadException (String message) {
        super(message);
    }
}
