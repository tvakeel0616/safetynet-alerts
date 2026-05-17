package com.safetynet.alerts.utils;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

public class AgeUtil {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yyyy");

    public static boolean isAdult(String dob) {
        LocalDate birthDate = LocalDate.parse(dob, FORMATTER);
        LocalDate today = LocalDate.now();

        int age = Period.between(birthDate, today).getYears();
        return age >= 18;
    }

    public static int getAge (String dob) {
        LocalDate birthDate = LocalDate.parse(dob, FORMATTER);
        LocalDate today = LocalDate.now();
        return Period.between(birthDate, today).getYears();
    }
}
