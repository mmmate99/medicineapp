package org.example.gyogyszer.service;

import org.example.gyogyszer.model.*;

public class ValidationService {

    public void validatePatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Beteg adatai nem lehetnek nullák");
        }
        if (patient.getWeightKg() <= 0) {
            throw new IllegalArgumentException("A testtömegnek pozitívnak kell lennie");
        }
        if (patient.getAgeYears() < 0) {
            throw new IllegalArgumentException("Az életkor nem lehet negatív");
        }
        if (patient.getName() == null || patient.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("A beteg neve nem lehet üres");
        }
    }

    public void validateDrug(Drug drug) {
        if (drug == null) {
            throw new IllegalArgumentException("Gyógyszer adatai nem lehetnek nullák");
        }
        if (drug.getMinDoseMgPerKg() >= drug.getMaxDoseMgPerKg()) {
            throw new IllegalArgumentException("A minimális dózis nem lehet nagyobb vagy egyenlő a maximálisnál");
        }
        if (drug.getMinDoseMgPerKg() <= 0) {
            throw new IllegalArgumentException("A minimális dózisnak pozitívnak kell lennie");
        }
    }

    public void validateDailyFrequency(int frequency, int maxFrequency) {
        if (frequency <= 0) {
            throw new IllegalArgumentException("A napi gyakoriságnak pozitívnak kell lennie");
        }
        if (frequency > maxFrequency) {
            throw new IllegalArgumentException(String.format(
                    "A napi gyakoriság nem lehet több, mint %d (a gyógyszer maximális napi adása)", maxFrequency));
        }
    }
}