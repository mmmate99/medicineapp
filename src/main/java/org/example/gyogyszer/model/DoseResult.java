package org.example.gyogyszer.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * A dózisszámítás teljes eredményét tároló modell osztály.
 * Egyben a history.json bejegyzéseinek alapja is.
 */

public class DoseResult {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String        id;
    private String        timestamp;

    // Bemenet
    private String        patientName;
    private int           patientAge;
    private double        patientWeightKg;
    private AgeGroup      ageGroup;
    private String        drugName;
    private double        doseMgPerKg;      // alkalmazott mg/kg érték
    private int           dailyFrequency;   // napi adások száma

    // Eredmény
    private double        singleDoseMg;     // egyszeri adag (mg)
    private double        dailyDoseMg;      // napi összadag (mg)
    private DoseStatus    status;
    private String        warningMessage;

    // Gson-hoz szükséges no-arg konstruktor
    public DoseResult() {}

    /**
     * Teljes konstruktor – a service hozza létre.
     */
    public DoseResult(Patient patient,
                      Drug drug,
                      double doseMgPerKg,
                      int dailyFrequency,
                      double singleDoseMg,
                      double dailyDoseMg,
                      DoseStatus status,
                      String warningMessage) {

        this.id              = UUID.randomUUID().toString();
        this.timestamp       = LocalDateTime.now().format(FORMATTER);

        this.patientName     = patient.getName();
        this.patientAge      = patient.getAgeYears();
        this.patientWeightKg = patient.getWeightKg();
        this.ageGroup        = patient.getAgeGroup();

        this.drugName        = drug.getName();
        this.doseMgPerKg     = doseMgPerKg;
        this.dailyFrequency  = dailyFrequency;

        this.singleDoseMg    = singleDoseMg;
        this.dailyDoseMg     = dailyDoseMg;
        this.status          = status;
        this.warningMessage  = warningMessage;
    }

    // ── Getterek ──────────────────────────────────────────────────────────

    public String     getId()              { return id; }
    public String     getTimestamp()       { return timestamp; }

    public String     getPatientName()     { return patientName; }
    public int        getPatientAge()      { return patientAge; }
    public double     getPatientWeightKg() { return patientWeightKg; }
    public AgeGroup   getAgeGroup()        { return ageGroup; }

    public String     getDrugName()        { return drugName; }
    public double     getDoseMgPerKg()     { return doseMgPerKg; }
    public int        getDailyFrequency()  { return dailyFrequency; }

    public double     getSingleDoseMg()    { return singleDoseMg; }
    public double     getDailyDoseMg()     { return dailyDoseMg; }
    public DoseStatus getStatus()          { return status; }
    public String     getWarningMessage()  { return warningMessage; }

    /**
     * Rövid összefoglaló szöveg – a history listában jelenik meg.
     */
    public String getSummary() {
        return "%s | %s | %.1f mg | %s"
                .formatted(timestamp, drugName, singleDoseMg, status.getDescription());
    }

    @Override
    public String toString() {
        return getSummary();
    }
}