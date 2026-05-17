package com.safetynet.alerts.services;

import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.globalexceptions.DataNotLoadException;
import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.utils.AgeUtil;
import com.safetynet.alerts.views.ResidentsByStation;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class FirestationService {

    public List<FireStation> getAllFireStations (SafetyNetAlertsDataLoad safetyNetAlertData){
        log.info("[FirestationService getAllFireStations] Called getAllFireStations");
        return safetyNetAlertData.getSafetyNet().getFirestations();
    }

    public FireStation addFireStation (FireStation firestation, SafetyNetAlertsDataLoad safetyNetAlertData){
        log.debug("[FirestationService addFireStation] Called addFireStation with details: {}", firestation.toString());
        safetyNetAlertData.getSafetyNet().getFirestations().add(firestation);
        safetyNetAlertData.reloadFileData();
        return firestation;
    }

    public FireStation updateFireStation (FireStation firestation, SafetyNetAlertsDataLoad safetyNetAlertData) throws DataNotFoundException {

        log.debug("[FirestationService updateFireStation] Called updateFireStation with details: {}", firestation.toString());
        List<FireStation> firestations = safetyNetAlertData.getSafetyNet().getFirestations();
        deleteFireStation(firestation, safetyNetAlertData);
        firestations.add(firestation);
        safetyNetAlertData.reloadFileData();
        log.info("[FirestationService updateFireStation] FireStation updated successfully");
        return firestation;
    }

    public FireStation deleteFireStation (FireStation firestation, SafetyNetAlertsDataLoad safetyNetAlertData) throws DataNotFoundException {

        log.debug("[FirestationService deleteFireStation] Called deleteFireStation with details: {}", firestation.toString());
        List<FireStation> firestations = safetyNetAlertData.getSafetyNet().getFirestations();
        for(FireStation station : firestations){
            if (firestation.getAddress().equals(station.getAddress())){
                firestations.remove(station);
                safetyNetAlertData.reloadFileData();
                log.info("[FirestationService deleteFireStation] FireStation deleted successfully");
                return firestation;
            }
        }
        throw new DataNotFoundException("FireStation not found");
    }

    public ResidentsByStation getResidentsByStation (int stationNumber, SafetyNetAlertsDataLoad safetyNetAlertData) {
        log.debug("[FirestationService getResidentsByStation] Called getResidentsByStation with details: {}", stationNumber);

        int noOfAdults = 0, noOfChildren = 0;
        List<Person> residents = new ArrayList<>();
        for(FireStation station : safetyNetAlertData.getSafetyNet().getFirestations()){
            if(stationNumber == station.getStation()){
                for(Person person : safetyNetAlertData.getSafetyNet().getPersons()){
                    if(station.getAddress().equals(person.getAddress())){
                        residents.add(person);
                        for(MedicalRecord record : safetyNetAlertData.getSafetyNet().getMedicalrecords()){
                            if(person.getFirstName().equals(record.getFirstName()) && person.getLastName().equals(record.getLastName())){
                                int i = AgeUtil.isAdult(record.getBirthdate()) ? noOfAdults++ : noOfChildren++;
                            }
                        }
                    }
                }
            }
        }

        if(!residents.isEmpty()){
            return setDetailsAsResident(noOfAdults, noOfChildren, stationNumber, residents);
        }
        else{
            throw new DataNotLoadException("Unable to load the ResidentsByStation Data for the station " + stationNumber);
        }

    }

    public ResidentsByStation setDetailsAsResident(int noOfAdults, int noOfChildren, int stationNumber, List<Person> residents){

        ResidentsByStation residentByStation = new ResidentsByStation();
        residentByStation.setNoOfAdults(noOfAdults);
        residentByStation.setNoOfChildren(noOfChildren);
        residentByStation.setStationNumber(stationNumber);
        residentByStation.setPersons(residents);
        return residentByStation;
    }
}
