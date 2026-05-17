package com.safetynet.alerts.services;

import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.utils.AgeUtil;
import com.safetynet.alerts.views.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
public class CustomAlertsService {

    @Autowired
    PersonService personService;

    @Autowired
    MedicalRecordService medicalRecordService;

    public ChildAlert getChildrenByAddress (String address, SafetyNetAlertsDataLoad safetyNetAlertData) {
        log.debug("[CustomAlertsService getChildrenByAddress] Called getChildrenByAddress with address: {}", address);

        ChildAlert childAlert = new ChildAlert();
        List<Adult> adults = new ArrayList<>();
        List<Child> children = new ArrayList<>();

        for(Person person : safetyNetAlertData.getSafetyNet().getPersons()){
            if(person.getAddress().equals(address)){
                for(MedicalRecord record : safetyNetAlertData.getSafetyNet().getMedicalrecords()){
                    if(person.getFirstName().equals(record.getFirstName()) && person.getLastName().equals(record.getLastName())){
                        if(AgeUtil.isAdult(record.getBirthdate())){
                            adults.add(new Adult(person.getFirstName(), person.getLastName()));
                        }
                        else{
                            children.add(new Child(person.getFirstName(), person.getLastName()));
                        }
                    }
                }
            }
        }

        childAlert.setChildren(children);
        childAlert.setHouseHoldMembers(adults);

        return childAlert;
    }

    public Set<String> getPhoneByStation (int stationNumber, SafetyNetAlertsDataLoad safetyNetAlertData) {
        log.debug("[CustomAlertsService getPhoneByStation] Called getPhoneByStation with details: {}", stationNumber);

        Set<String> phoneNumbers = new LinkedHashSet<>();

        for(FireStation station : safetyNetAlertData.getSafetyNet().getFirestations()){
            if(stationNumber == station.getStation()){
                for(Person person : safetyNetAlertData.getSafetyNet().getPersons()){
                    if(station.getAddress().equals(person.getAddress())){
                        phoneNumbers.add(person.getPhone());
                    }
                }
            }
        }
        return  phoneNumbers;
    }

    public Set<String> getEmailByCity(String city, SafetyNetAlertsDataLoad safetyNetAlertData){

        log.debug("[CustomAlertsService getEmailByCity] Called getEmailByCity with details: {}", city);
        Set<String> emails = new LinkedHashSet<>();

        for(Person person : safetyNetAlertData.getSafetyNet().getPersons()){
            if(person.getCity().equals(city)){
                emails.add(person.getEmail());
            }
        }
        return emails;
    }

    public ResidentsByAddress getFireStationByAddress (String address, SafetyNetAlertsDataLoad safetyNetAlertsDataLoad){

        ResidentsByAddress residentsByAddress = new ResidentsByAddress();
        residentsByAddress.setStationNumber(this.getStationNumberByAddress(address, safetyNetAlertsDataLoad));

        List<ResidentWithMedication> residentsWithMedicationList = new ArrayList<>();
        List<Person> personList = personService.getPersonsByAddress(address, safetyNetAlertsDataLoad);
        for(Person person : personList){
            ResidentWithMedication residentWithMedication = getResidentWithMedication(person, safetyNetAlertsDataLoad);
            residentsWithMedicationList.add(residentWithMedication);
            residentsByAddress.setResidentWithMedication(residentsWithMedicationList);
        }
        return residentsByAddress;
    }

    private int getStationNumberByAddress (String address, SafetyNetAlertsDataLoad safetyNetAlertsDataLoad){
            
        for(FireStation station : safetyNetAlertsDataLoad.getSafetyNet().getFirestations()){
            if(station.getAddress().equals(address)){
                return station.getStation();
            }
        }
        return 0;
    }

    private ResidentWithMedication getResidentWithMedication (Person person, SafetyNetAlertsDataLoad safetyNetAlertsDataLoad){

        ResidentWithMedication residentWithMedication = new ResidentWithMedication();
        MedicalRecord medicalRecord = medicalRecordService.getMedicalRecordByName(safetyNetAlertsDataLoad, person.getFirstName(), person.getLastName());
        residentWithMedication.setFirstName(person.getFirstName());
        residentWithMedication.setLastName(person.getLastName());
        residentWithMedication.setPhoneNumber(person.getPhone());
        residentWithMedication.setMedications(medicalRecord.getMedications());
        residentWithMedication.setAllergies(medicalRecord.getAllergies());
        residentWithMedication.setAge(AgeUtil.getAge(medicalRecord.getBirthdate()));
        return residentWithMedication;
    }


    public List<HouseHoldsByStation> getHouseholdsByFireStation (List<Integer> stations, SafetyNetAlertsDataLoad safetyNetAlertsDataLoad){

        List<HouseHoldsByStation> houseHoldsByStationsList = new ArrayList<>();

        for(int station : stations){
            List<HouseHoldsAddressGroup> houseHoldsAddressGroupList = new ArrayList<>();
            HouseHoldsByStation houseHoldsByStation = new HouseHoldsByStation();
            for (FireStation firestation : safetyNetAlertsDataLoad.getSafetyNet().getFirestations()){
                if(firestation.getStation() == station){
                    houseHoldsByStation.setStationNumber(station);
                    HouseHoldsAddressGroup houseHoldsAddressGroup = new HouseHoldsAddressGroup();
                    houseHoldsAddressGroup.setAddress(firestation.getAddress());
                    List<ResidentWithMedication> residentsWithMedicationList = new ArrayList<>();
                    for(Person person : safetyNetAlertsDataLoad.getSafetyNet().getPersons()){
                        if(person.getAddress().equals(firestation.getAddress())){
                            ResidentWithMedication residentWithMedication = getResidentWithMedication(person, safetyNetAlertsDataLoad);
                            residentsWithMedicationList.add(residentWithMedication);
                        }
                    }
                    houseHoldsAddressGroup.setResidentsWithMedication(residentsWithMedicationList);
                    houseHoldsAddressGroupList.add(houseHoldsAddressGroup);
                }
            }
            houseHoldsByStation.setHouseHoldsAddressGroupList(houseHoldsAddressGroupList);
            houseHoldsByStationsList.add(houseHoldsByStation);
        }
        return houseHoldsByStationsList;
    }

    public List<ResidentWithMedication> getHouseholdByLastName (String lastName, SafetyNetAlertsDataLoad safetyNetAlertsDataLoad){

        List<ResidentWithMedication> residentsWithMedicationList = new ArrayList<>();
        List<Person> personList = safetyNetAlertsDataLoad.getSafetyNet().getPersons();
        for(Person person : personList){
            if(person.getLastName().equals(lastName)){
                ResidentWithMedication residentWithMedication = getResidentWithMedicationByLastName(person, safetyNetAlertsDataLoad);
                residentsWithMedicationList.add(residentWithMedication);
            }
        }
        return residentsWithMedicationList;
    }

    private ResidentWithMedication getResidentWithMedicationByLastName (Person person, SafetyNetAlertsDataLoad safetyNetAlertsDataLoad){

        ResidentWithMedication residentWithMedication = new ResidentWithMedication();
        MedicalRecord medicalRecord = medicalRecordService.getMedicalRecordByName(safetyNetAlertsDataLoad, person.getFirstName(), person.getLastName());
        residentWithMedication.setFirstName(person.getFirstName());
        residentWithMedication.setLastName(person.getLastName());
        residentWithMedication.setEmailAddress(person.getEmail());
        residentWithMedication.setAddress(person.getAddress());
        residentWithMedication.setMedications(medicalRecord.getMedications());
        residentWithMedication.setAllergies(medicalRecord.getAllergies());
        residentWithMedication.setAge(AgeUtil.getAge(medicalRecord.getBirthdate()));
        return residentWithMedication;
    }
}
