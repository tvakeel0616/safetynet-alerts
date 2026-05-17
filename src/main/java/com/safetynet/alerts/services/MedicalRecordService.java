package com.safetynet.alerts.services;

import com.safetynet.alerts.globalexceptions.DataNotFoundException;
import com.safetynet.alerts.globalexceptions.GlobalExceptionHandler;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.repository.SafetyNetAlertsDataLoad;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class MedicalRecordService {

    public List<MedicalRecord> getAllMedicalRecords (SafetyNetAlertsDataLoad safetyNetAlertData){
        log.info("[MedicalRecordService getAllMedicalRecords] Called getAllMedicalRecords");
        return safetyNetAlertData.getSafetyNet().getMedicalrecords();
    }

    public MedicalRecord addMedicalRecord (MedicalRecord medicalrecord, SafetyNetAlertsDataLoad safetyNetAlertData){
        log.debug("[MedicalRecordService addMedicalRecord] Called addMedicalRecord with details: {}", medicalrecord.toString());
        safetyNetAlertData.getSafetyNet().getMedicalrecords().add(medicalrecord);
        safetyNetAlertData.reloadFileData();
        return medicalrecord;
    }

    public MedicalRecord updateMedicalRecord (MedicalRecord medicalrecord, SafetyNetAlertsDataLoad safetyNetAlertData) throws DataNotFoundException {
        log.debug("[MedicalRecordService updateMedicalRecord] Called updateMedicalRecord with details: {}", medicalrecord.toString());
        List<MedicalRecord> medicalrecords = safetyNetAlertData.getSafetyNet().getMedicalrecords();
        deleteMedicalRecord(medicalrecord, safetyNetAlertData);
        medicalrecords.add(medicalrecord);
        safetyNetAlertData.reloadFileData();
        log.info("[MedicalRecordService updateMedicalRecord] Medical Record updated successfully");
        return medicalrecord;
    }

    public MedicalRecord deleteMedicalRecord (MedicalRecord medicalrecord, SafetyNetAlertsDataLoad safetyNetAlertData) throws DataNotFoundException {
        log.debug("[MedicalRecordService deleteMedicalRecord] Called deleteMedicalRecord with details: {}", medicalrecord.toString());
        List<MedicalRecord> medicalrecords = safetyNetAlertData.getSafetyNet().getMedicalrecords();
        for(MedicalRecord record : medicalrecords){
            if (medicalrecord.getFirstName().equals(record.getFirstName()) && medicalrecord.getLastName().equals(record.getLastName())){
                medicalrecords.remove(record);
                safetyNetAlertData.reloadFileData();
                log.info("[MedicalRecordService deleteMedicalRecord] Medical Record deleted successfully");
                return medicalrecord;
            }
        }
        throw new DataNotFoundException("Medical Record Not found");
    }

    public MedicalRecord getMedicalRecordByName (SafetyNetAlertsDataLoad safetyNetAlertData, String firstName, String lastName){

        for(MedicalRecord medicalrecord : safetyNetAlertData.getSafetyNet().getMedicalrecords()){
            if (medicalrecord.getFirstName().equals(firstName) && medicalrecord.getLastName().equals(lastName)){
                return medicalrecord;
            }
        }
        return null;
    }
}
