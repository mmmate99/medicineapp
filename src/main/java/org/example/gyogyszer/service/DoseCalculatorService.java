package org.example.gyogyszer.service;

import org.example.gyogyszer.model.*;

/**
 * Dózisszámítás üzleti logikája - ez a legfontosabb tesztelendő komponens
 */
public class DoseCalculatorService {

    private final ValidationService validationService;

    public DoseCalculatorService() {
        this.validationService = new ValidationService();
    }

    /**
     * Fő számítási metódus - tesztelhető üzleti logika
     */
    public DoseResult calculate(Patient patient, Drug drug, double customDoseMgPerKg, int dailyFrequency) {
        // Validációk
        validationService.validatePatient(patient);
        validationService.validateDrug(drug);
        validationService.validateDailyFrequency(dailyFrequency, drug.getMaxDailyFrequency());

        // Életkori szorzó alkalmazása
        double ageMultiplier = patient.getAgeGroup().getDoseMultiplier();

        // Alap dózis meghatározása (ha custom 0, akkor default)
        double doseMgPerKg = customDoseMgPerKg > 0 ? customDoseMgPerKg : drug.getDefaultDoseMgPerKg();

        // Életkori korrekció
        double adjustedDose = doseMgPerKg * ageMultiplier;

        // Egyszeri dózis számítása
        double singleDoseMg = patient.getWeightKg() * adjustedDose;
        double dailyDoseMg = singleDoseMg * dailyFrequency;

        // Státusz és figyelmeztetés meghatározása
        DoseStatus status = determineStatus(drug, adjustedDose);
        String warning = generateWarning(drug, adjustedDose, patient);

        return new DoseResult(patient, drug, adjustedDose, dailyFrequency,
                singleDoseMg, dailyDoseMg, status, warning);
    }

    /**
     * Dózis státuszának meghatározása
     */
    private DoseStatus determineStatus(Drug drug, double calculatedDoseMgPerKg) {
        double min = drug.getMinDoseMgPerKg();
        double max = drug.getMaxDoseMgPerKg();

        if (calculatedDoseMgPerKg > max * 1.5) {
            return DoseStatus.DANGEROUS;
        } else if (calculatedDoseMgPerKg > max) {
            return DoseStatus.HIGH;
        } else if (calculatedDoseMgPerKg < min) {
            return DoseStatus.LOW;
        } else {
            return DoseStatus.OK;
        }
    }

    /**
     * Figyelmeztető üzenet generálása
     */
    private String generateWarning(Drug drug, double calculatedDoseMgPerKg, Patient patient) {
        double min = drug.getMinDoseMgPerKg();
        double max = drug.getMaxDoseMgPerKg();

        if (calculatedDoseMgPerKg > max * 1.5) {
            return String.format("VESZÉLYES dózis! Az ajánlott maximum %.1f mg/kg, Ön %.1f mg/kg-t adott meg. %.1f kg-os betegnél ez %s túladagolást jelent!",
                    max, calculatedDoseMgPerKg, patient.getWeightKg(),
                    patient.getAgeGroup().getLabel());
        } else if (calculatedDoseMgPerKg > max) {
            return String.format("Figyelmeztetés: Az ajánlott maximum %.1f mg/kg, Ön %.1f mg/kg-t adott meg.",
                    max, calculatedDoseMgPerKg);
        } else if (calculatedDoseMgPerKg < min) {
            return String.format("Megjegyzés: Az ajánlott minimum %.1f mg/kg, Ön %.1f mg/kg-t adott meg. Lehet, hogy a dózis nem lesz eléggé hatékony.",
                    min, calculatedDoseMgPerKg);
        }
        return "A dózis az ajánlott tartományon belül van.";
    }
}