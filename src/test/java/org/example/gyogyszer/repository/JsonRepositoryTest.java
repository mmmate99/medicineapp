package org.example.gyogyszer.repository;

import org.example.gyogyszer.model.DoseStatus;
import org.example.gyogyszer.model.Drug;
import org.example.gyogyszer.model.DoseResult;
import org.example.gyogyszer.model.Patient;
import org.junit.jupiter.api.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonRepositoryTest {

    private JsonRepository repository;
    private Path testDataDir;

    @BeforeEach
    void setUp() throws IOException {
        // Teszteléshez külön könyvtárat használunk
        testDataDir = Paths.get(System.getProperty("java.io.tmpdir"), "dosecalc_test");
        System.setProperty("user.dir", testDataDir.toString());

        repository = new JsonRepository();
    }

    @AfterEach
    void tearDown() throws IOException {
        // Tesztadatok törlése
        if (Files.exists(testDataDir)) {
            Files.walk(testDataDir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try { Files.deleteIfExists(path); }
                        catch (IOException e) { e.printStackTrace(); }
                    });
        }
    }

    @Test
    void testSaveAndLoadDrugs() {
        Drug drug = new Drug("Teszt gyógyszer", "Hatóanyag", 5, 15, 10, 3);
        repository.addDrug(drug);

        List<Drug> drugs = repository.loadDrugs();
        assertFalse(drugs.isEmpty());

        // Keressük meg a hozzáadott gyógyszert
        Drug found = drugs.stream()
                .filter(d -> d.getName().equals("Teszt gyógyszer"))
                .findFirst()
                .orElse(null);

        assertNotNull(found);
        assertEquals("Teszt gyógyszer", found.getName());
        assertEquals("Hatóanyag", found.getActiveIngredient());
    }

    @Test
    void testDeleteDrug() {
        Drug drug = new Drug("Törlendő", "Hatóanyag", 5, 15, 10, 3);
        repository.addDrug(drug);

        List<Drug> before = repository.loadDrugs();
        int sizeBefore = before.size();

        repository.deleteDrug(drug.getId());

        List<Drug> after = repository.loadDrugs();
        assertEquals(sizeBefore - 1, after.size());
    }

    @Test
    void testAddToHistory() {
        Patient patient = new Patient("Teszt Elek", 30, 70);
        Drug drug = new Drug("Teszt gyógyszer", "Hatóanyag", 5, 15, 10, 3);

        DoseResult result = new DoseResult(patient, drug, 10, 3, 700, 2100,
                DoseStatus.OK, "Teszt figyelmeztetés");

        repository.addToHistory(result);
        List<DoseResult> history = repository.loadHistory();

        assertFalse(history.isEmpty());
        assertEquals("Teszt Elek", history.get(0).getPatientName());
    }
}