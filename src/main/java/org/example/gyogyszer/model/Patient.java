package org.example.gyogyszer.model;

/**
 * Egy beteget reprezentáló modell osztály.
 * A dózisszámítás bemeneti adata.
 */
public class Patient {

    private String name;
    private int    ageYears;
    private double weightKg;
    private String notes;

    // Gson-hoz szükséges no-arg konstruktor
    public Patient() {}

    public Patient(String name, int ageYears, double weightKg) {
        if (weightKg <= 0)  throw new IllegalArgumentException("A testtömeg pozitív szám kell legyen.");
        if (ageYears < 0)   throw new IllegalArgumentException("Az életkor nem lehet negatív.");
        this.name      = name;
        this.ageYears  = ageYears;
        this.weightKg  = weightKg;
    }

    /**
     * Az életkor alapján meghatározza az életkori csoportot.
     */
    public AgeGroup getAgeGroup() {
        return AgeGroup.fromAge(ageYears);
    }

    // ── Getterek / setterek ──────────────────────────────────────────────

    public String getName()           { return name; }
    public void   setName(String n)   { this.name = n; }

    public int    getAgeYears()           { return ageYears; }
    public void   setAgeYears(int age)    { this.ageYears = age; }

    public double getWeightKg()              { return weightKg; }
    public void   setWeightKg(double weight) { this.weightKg = weight; }

    public String getNotes()            { return notes; }
    public void   setNotes(String notes){ this.notes = notes; }

    @Override
    public String toString() {
        return "%s (%d év, %.1f kg)".formatted(name, ageYears, weightKg);
    }
}
