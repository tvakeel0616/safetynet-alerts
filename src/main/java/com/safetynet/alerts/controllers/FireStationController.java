package com.safetynet.alerts.controllers;


import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.globalexceptions.DataNotLoadException;
import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.views.ResidentsByStation;
import com.safetynet.alerts.services.FirestationService;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 *
 * This controller class is used to handle all the firestations
 */
@RestController
@RequestMapping("/firestation")
public class FireStationController {

    @Autowired
    SafetyNetAlertsDataLoad safetyNetAlertData;

    @Autowired
    FirestationService firestationService;


    /**
     *
     * This method is used to return the list of all the firestations.
     * @return
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<FireStation> getFireStations (){
        return firestationService.getAllFireStations(safetyNetAlertData);
    }


    /**
     *
     * This method is used to add the firestation
     * @param firestation
     * @return
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FireStation addFireStation(@RequestBody FireStation firestation){
        return firestationService.addFireStation(firestation, safetyNetAlertData);
    }


    /**
     *
     * This method is used to update the firestation.
     * @param firestation
     * @return
     */
    @PutMapping
    public FireStation updateFireStation(@RequestBody FireStation firestation) {
        try{
            return firestationService.updateFireStation(firestation, safetyNetAlertData);
        }
        catch (DataNotFoundException e){
            throw new DataNotFoundException("FireStation not found");
        }
    }


    /**
     *
     * This method is used to delete the firestation.
     * @param firestation
     * @return
     */
    @DeleteMapping
    public FireStation DeleteFireStation(@RequestBody FireStation firestation) {
        try{
            return firestationService.deleteFireStation(firestation, safetyNetAlertData);
        }
        catch (DataNotFoundException e){
            throw new DataNotFoundException("FireStation not found");
        }
    }


    /**
     *
     * This method is used to get the list of all the residents by station.
     * @param stationNumber
     * @return
     */
    @GetMapping(params = "stationNumber")
    public ResidentsByStation getResidentsByStation (@RequestParam int stationNumber){

        try{
            return firestationService.getResidentsByStation(stationNumber, safetyNetAlertData);
        }
        catch (DataNotLoadException e){
            throw new DataNotLoadException("Unable to retrieve Residents By Station " + stationNumber);
        }
    }
}
