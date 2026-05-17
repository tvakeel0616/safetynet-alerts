package com.safetynet.alerts.controllers;


import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.model.*;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.services.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Handle People requests
 */
@RestController
@RequestMapping("/person")
public class PersonController {

    @Autowired
    SafetyNetAlertsDataLoad safetyNetAlertData;

    @Autowired
    PersonService personService;

    /**
     * This method is used to return the list of all the persons.
     *
     * @return List of people
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<Person> getPersons (){
        return personService.getAllPersons(safetyNetAlertData);
    }

    /**
     * This method is used to take the person object and add it to the list of persons
     * @param person
     * @return
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Person addPerson(@RequestBody Person person){
        personService.addPerson(person, safetyNetAlertData);
        return person;
    }


    /**
     *
     * This method id used to update the existing person
     * @param person
     * @return
     */
    @PutMapping
    public Person updatePerson(@RequestBody Person person) {
        try{
            return personService.updatePerson(person, safetyNetAlertData);
        }
        catch (DataNotFoundException e){
            throw new DataNotFoundException("Person not found");
        }
    }

    /**
     *
     * This method is used to delete the existing person
     * @param person
     * @return
     */
    @DeleteMapping
    public Person deletePerson(@RequestBody Person person) {
        try{
            return personService.deletePerson(person, safetyNetAlertData);
        }
        catch (DataNotFoundException e){
            throw new DataNotFoundException("Person not found");
        }
    }
}
