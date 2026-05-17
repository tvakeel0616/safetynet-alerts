package com.safetynet.alerts.views;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HouseHoldsAddressGroup {

    private String address;
    private List<ResidentWithMedication> residentsWithMedication;
}
