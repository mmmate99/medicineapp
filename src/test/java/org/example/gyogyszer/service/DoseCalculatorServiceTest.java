package org.example.gyogyszer.service;

import org.example.gyogyszer.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoseCalculatorServiceTest {

    private DoseCalculatorService calculator;
    private Patient testPatient;
    private Drug testDrug;

    @BeforeEach
    void setUp() {
        calculator = new DoseCalculatorService();
        testPatient = new Patient("Teszt Elek", 30, 70);
        testDrug = new Drug("Paracetamol", "Paracetamol", 10.0, 15.0, 12.5, 4);
    }

    @Test
    void testCalculateWithDefaultDose() {
        DoseResult result = calculator.calculate(testPatient, testDrug, 0, 3);

        // Alap dózis (12.5) * felnőtt szorzó(1.0) * 70kg = 875 mg
        assertEquals(875.0, result.getSingleDoseMg(), 0.1);
        assertEquals(2625.0, result.getDailyDoseMg(), 0.1);
        assertEquals(DoseStatus.OK, result.getStatus());
    }

    @Test
    void testCalculateWithCustomDose() {
        DoseResult result = calculator.calculate(testPatient, testDrug, 20.0, 2);

        // 20 mg/kg * 70 = 1400 mg
        assertEquals(1400.0, result.getSingleDoseMg(), 0.1);
        assertEquals(DoseStatus.HIGH, result.getStatus());
        assertTrue(result.getWarningMessage().contains("maximum"));
    }

    @Test
    void testCalculateWithInfant() {
        Patient infant = new Patient("Csecsemő", 1, 8);
        DoseResult result = calculator.calculate(infant, testDrug, 12.5, 3);

        // 12.5 * 0.5 (csecsemő szorzó) * 8 = 50 mg
        assertEquals(50.0, result.getSingleDoseMg(), 0.1);
        assertEquals("Csecsemő (0–2 év)", result.getAgeGroup().getLabel());
    }

    @Test
    void testCalculateWithElderly() {
        Patient elderly = new Patient("Nagymama", 75, 65);
        DoseResult result = calculator.calculate(elderly, testDrug, 12.5, 3);

        // 12.5 * 0.75 (idős szorzó) * 65 = 609.375 mg
        assertEquals(609.375, result.getSingleDoseMg(), 0.1);
        assertEquals("Idős (65+ év)", result.getAgeGroup().getLabel());
    }

    @Test
    void testDangerousDose() {
        DoseResult result = calculator.calculate(testPatient, testDrug, 30.0, 4);

        // 30 mg/kg > max(15) * 1.5 = 22.5 -> DANGEROUS
        assertEquals(DoseStatus.DANGEROUS, result.getStatus());
        assertTrue(result.getWarningMessage().contains("VESZÉLYES"));
    }

    @Test
    void testLowDose() {
        DoseResult result = calculator.calculate(testPatient, testDrug, 5.0, 1);

        assertEquals(DoseStatus.LOW, result.getStatus());
        assertTrue(result.getWarningMessage().contains("minimum"));
    }

    @Test
    void testInvalidPatientThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.calculate(null, testDrug, 12.5, 3);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            Patient invalid = new Patient("", 30, 70);
            calculator.calculate(invalid, testDrug, 12.5, 3);
        });
    }

    @Test
    void testInvalidFrequencyThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.calculate(testPatient, testDrug, 12.5, 10); // max 4
        });
    }
}