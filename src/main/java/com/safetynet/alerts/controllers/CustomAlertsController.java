package com.safetynet.alerts.controllers;


import com.safetynet.alerts.globalexceptions.DataNotLoadException;
import com.safetynet.alerts.views.ChildAlert;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.services.CustomAlertsService;
import com.safetynet.alerts.views.HouseHoldsByStation;
import com.safetynet.alerts.views.ResidentWithMedication;
import com.safetynet.alerts.views.ResidentsByAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;


/**
 *
 * This controller class is used to handle all the custom endpoints.
 */
@RestController
@RequestMapping("")
public class CustomAlertsController {


    @Autowired
    SafetyNetAlertsDataLoad safetyNetAlertData;

    @Autowired
    CustomAlertsService customAlertsService;

    /**
     *
     * This method is used to get the list of all the children by the address
     * @param address
     * @return
     */
    @GetMapping(value = "/childAlert", params = "address")
    public ChildAlert getChildrenByAddress (@RequestParam String address){
        return customAlertsService.getChildrenByAddress(address, safetyNetAlertData);
    }


    /**
     *
     * This method is used to get the list of all the phones by station.
     * @param stationNumber
     * @return
     */
    @GetMapping(value = "/phoneAlert", params = "stationNumber")
    public Set<String> getPhoneByStation (@RequestParam int stationNumber){

        try{
            return customAlertsService.getPhoneByStation(stationNumber, safetyNetAlertData);
        }
        catch (DataNotLoadException e){
            throw new DataNotLoadException("Unable to retrieve Phone numbers By Station " + stationNumber);
        }
    }


    /**
     *
     * This method is used to get the list of all community emails by the city
     * @param city
     * @return
     */
    @GetMapping(value = "/communityEmail", params = "city")
    public Set<String> getEmailByCity (@RequestParam String city){

        try{
            return customAlertsService.getEmailByCity(city, safetyNetAlertData);
        }
        catch (DataNotLoadException e){
            throw new DataNotLoadException("Unable to retrieve Emails By City " + city);
        }
    }

    /**
     * This method is used to get the fire station and the list of all the residents and medical history in that address.
     * @param address
     * @return
     */
    @GetMapping(value = "/fire", params = "address")
    public ResidentsByAddress getFireStationByAddress (@RequestParam String address){
        return customAlertsService.getFireStationByAddress(address, safetyNetAlertData);
    }


    /**
     * This method is used to get the households by fire station along with the medical history details.
     * @param stations
     * @return
     */
    @GetMapping(value = "/flood/stations", params = "stations")
    public List<HouseHoldsByStation> getHouseholdsByFireStation (@RequestParam List<Integer> stations){

        return customAlertsService.getHouseholdsByFireStation(stations, safetyNetAlertData);
    }


    /**
     * This method is used to get the households by last name along with the medical history details.
     * @param lastName
     * @return
     */
    @GetMapping(value = "/personInfoLastName/{lastName}")
    public List<ResidentWithMedication> getHouseholdByLastName (@PathVariable String lastName){
        return customAlertsService.getHouseholdByLastName(lastName, safetyNetAlertData);
    }
}
