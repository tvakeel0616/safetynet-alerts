package com.safetynet.alerts.services;


import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.globalexceptions.GlobalExceptionHandler;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.views.ResidentWithMedication;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class PersonService {

    public List<Person> getAllPersons (SafetyNetAlertsDataLoad safetyNetAlertData){
        log.info("[PersonService getAllPersons] Called getAllPersons");
        return safetyNetAlertData.getSafetyNet().getPersons();
    }

    public Person addPerson (Person person, SafetyNetAlertsDataLoad safetyNetAlertData){
        log.debug("[PersonService addPerson] Called addPerson with details: {}", person.toString());
        safetyNetAlertData.getSafetyNet().getPersons().add(person);
        safetyNetAlertData.reloadFileData();
        log.info("[PersonService addPerson] Person added successfully");
        return person;
    }

    public Person updatePerson (Person person, SafetyNetAlertsDataLoad safetyNetAlertData) throws DataNotFoundException {
        log.debug("[PersonService updatePerson] Called updatePerson with details: {}", person.toString());
        List<Person> persons = safetyNetAlertData.getSafetyNet().getPersons();
        deletePerson(person, safetyNetAlertData);
        persons.add(person);
        safetyNetAlertData.reloadFileData();
        log.info("[PersonService updatePerson] Person updated successfully");
        return person;
    }

    public Person deletePerson (Person person, SafetyNetAlertsDataLoad safetyNetAlertData) throws DataNotFoundException {

        log.debug("[PersonService deletePerson] Called deletePerson with details: {}", person.toString());
        List<Person> persons = safetyNetAlertData.getSafetyNet().getPersons();
        for(Person prsn : persons){
            if (person.getFirstName().equals(prsn.getFirstName()) && person.getLastName().equals(prsn.getLastName())){
                persons.remove(prsn);
                safetyNetAlertData.reloadFileData();
                log.info("[PersonService deletePerson] Person deleted successfully");
                return person;
            }
        }
        throw new DataNotFoundException("Person not found");
    }

    public List<Person> getPersonsByAddress (String address, SafetyNetAlertsDataLoad safetyNetAlertsDataLoad){

        log.debug("[PersonService getPersonByAddress] Called getPersonByAddress with details: {}", address);
        List<Person> personList = new ArrayList<>();

        for(Person person : safetyNetAlertsDataLoad.getSafetyNet().getPersons()){
            if(person.getAddress().equals(address)){
                personList.add(person);
            }
        }
        return personList;
    }
}
