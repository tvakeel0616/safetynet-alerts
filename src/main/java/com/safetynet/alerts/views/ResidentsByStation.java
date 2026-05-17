package com.safetynet.alerts.views;

import com.safetynet.alerts.model.Person;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResidentsByStation {

    private int stationNumber;
    private int noOfAdults;
    private int noOfChildren;
    private List<Person> persons;

}
