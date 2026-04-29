package org.example.gyogyszer.model;

import java.util.UUID;

/**
 * Egy gyógyszert reprezentáló modell osztály.
 * Tartalmazza a dózisszámításhoz szükséges összes paramétert.
 */
public class Drug {

    private String id;
    private String name;
    private String activeIngredient;
    private double minDoseMgPerKg;   // minimális adag mg/kg
    private double maxDoseMgPerKg;   // maximális adag mg/kg
    private double defaultDoseMgPerKg;
    private int maxDailyFrequency;   // napi maximális adások száma
    private String unit;             // pl. "mg", "ml"
    private String notes;

    // Gson-hoz szükséges no-arg konstruktor
    public Drug() {}

    public Drug(String name,
                String activeIngredient,
                double minDoseMgPerKg,
                double maxDoseMgPerKg,
                double defaultDoseMgPerKg,
                int maxDailyFrequency) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.activeIngredient = activeIngredient;
        this.minDoseMgPerKg = minDoseMgPerKg;
        this.maxDoseMgPerKg = maxDoseMgPerKg;
        this.defaultDoseMgPerKg = defaultDoseMgPerKg;
        this.maxDailyFrequency = maxDailyFrequency;
        this.unit = "mg";
    }

    // ── Getterek / setterek ──────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getActiveIngredient() { return activeIngredient; }
    public void setActiveIngredient(String activeIngredient) {
        this.activeIngredient = activeIngredient;
    }

    public double getMinDoseMgPerKg() { return minDoseMgPerKg; }
    public void setMinDoseMgPerKg(double minDoseMgPerKg) {
        this.minDoseMgPerKg = minDoseMgPerKg;
    }

    public double getMaxDoseMgPerKg() { return maxDoseMgPerKg; }
    public void setMaxDoseMgPerKg(double maxDoseMgPerKg) {
        this.maxDoseMgPerKg = maxDoseMgPerKg;
    }

    public double getDefaultDoseMgPerKg() { return defaultDoseMgPerKg; }
    public void setDefaultDoseMgPerKg(double defaultDoseMgPerKg) {
        this.defaultDoseMgPerKg = defaultDoseMgPerKg;
    }

    public int getMaxDailyFrequency() { return maxDailyFrequency; }
    public void setMaxDailyFrequency(int maxDailyFrequency) {
        this.maxDailyFrequency = maxDailyFrequency;
    }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return name + " (" + activeIngredient + ")";
    }
}
