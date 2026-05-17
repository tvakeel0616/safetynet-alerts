package com.safetynet.alerts.views;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.safetynet.alerts.model.MedicalRecord;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ResidentWithMedication {

    private String firstName;
    private String lastName;
    private int age;
    private String address;
    private String emailAddress;
    private String phoneNumber;
    private String [] medications;
    private String [] allergies;
}
