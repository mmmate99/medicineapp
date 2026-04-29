package org.example.gyogyszer.model;

/**
 * A kiszámított dózis státusza.
 * A felhasználói felületen különböző színekkel jelenik meg.
 */
public enum DoseStatus {
    OK        ("Megfelelő dózis",          "status-ok"),
    LOW       ("Dózis az ajánlott alatt",  "status-low"),
    HIGH      ("Dózis az ajánlott felett", "status-high"),
    DANGEROUS ("Veszélyesen magas dózis!", "status-dangerous");

    private final String description;
    /** CSS class neve a JavaFX stílusozáshoz */
    private final String cssClass;

    DoseStatus(String description, String cssClass) {
        this.description = description;
        this.cssClass    = cssClass;
    }

    public String getDescription() { return description; }
    public String getCssClass()    { return cssClass; }
}
