package com.safetynet.alerts.controllers;


import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import com.safetynet.alerts.services.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


/**
 *
 * This controller class handles the Medical records of the Persons
 */
@RestController
@RequestMapping("/medicalrecord")
public class MedicalRecordController {

    @Autowired
    SafetyNetAlertsDataLoad safetyNetAlertData;

    @Autowired
    MedicalRecordService medicalRecordService;


    /**
     *
     * This method returns the list of all the medical records
     * @return
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<MedicalRecord> getMedicalRecords() {
        return medicalRecordService.getAllMedicalRecords(safetyNetAlertData);
    }


    /**
     *
     * This method is used to add the medical record
     * @param medicalrecord
     * @return
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicalRecord addMedicalRecord(@RequestBody MedicalRecord medicalrecord) {
        return medicalRecordService.addMedicalRecord(medicalrecord, safetyNetAlertData);
    }


    /**
     *
     * This method is used to update the existing medical record
     * @param medicalrecord
     * @return
     */
    @PutMapping
    public MedicalRecord updateMedicalRecord(@RequestBody MedicalRecord medicalrecord) {
        try {
            return medicalRecordService.updateMedicalRecord(medicalrecord, safetyNetAlertData);
        } catch (DataNotFoundException e) {
            throw new DataNotFoundException("Medical Record not found");
        }
    }


    /**
     *
     * This method is used to delete the medical record
     * @param medicalrecord
     * @return
     */
    @DeleteMapping
    public MedicalRecord deleteMedicalRecord(@RequestBody MedicalRecord medicalrecord) {
        try {
            medicalRecordService.deleteMedicalRecord(medicalrecord, safetyNetAlertData);
            return medicalrecord;
        } catch (DataNotFoundException e) {
            throw new DataNotFoundException("Medical Record not found");
        }
    }
}
