package org.example.gyogyszer.model;

/**
 * Életkori csoportok a dózismódosításhoz.
 * Minden csoport egy szorzót határoz meg az alap mg/kg értékhez képest.
 */
public enum AgeGroup {

    INFANT   ("Csecsemő (0–2 év)",    0,   2,  0.5),
    CHILD    ("Gyermek (2–12 év)",     2,  12,  0.75),
    TEENAGER ("Serdülő (12–18 év)",   12,  18,  0.9),
    ADULT    ("Felnőtt (18–65 év)",   18,  65,  1.0),
    ELDERLY  ("Idős (65+ év)",        65, 150,  0.75);

    private final String label;
    private final int minAge;
    private final int maxAge;
    private final double doseMultiplier;

    AgeGroup(String label, int minAge, int maxAge, double doseMultiplier) {
        this.label = label;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.doseMultiplier = doseMultiplier;
    }

    /**
     * Életkor alapján visszaadja a megfelelő csoportot.
     */
    public static AgeGroup fromAge(int age) {
        for (AgeGroup group : values()) {
            if (age >= group.minAge && age < group.maxAge) {
                return group;
            }
        }
        return ELDERLY;
    }

    public String getLabel()          { return label; }
    public int    getMinAge()         { return minAge; }
    public int    getMaxAge()         { return maxAge; }
    public double getDoseMultiplier() { return doseMultiplier; }

    @Override
    public String toString() { return label; }
}
