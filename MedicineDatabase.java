// MedicineDatabase.java
import java.util.*;

public class MedicineDatabase {
    private final Map<String, Medicine> medicines = new LinkedHashMap<>();

    public MedicineDatabase() {
        // Pre-populate in-memory database (you can edit/add here)
        addMedicine(new Medicine("Paracetamol", 10.0, 100));
        addMedicine(new Medicine("Amoxicillin", 25.5, 50));
        addMedicine(new Medicine("Cetirizine", 15.0, 75));
        addMedicine(new Medicine("Cough Syrup", 55.0, 40));
        addMedicine(new Medicine("Vitamin C", 30.0, 90));
        addMedicine(new Medicine("Pain Relief Gel", 45.0, 30));
        addMedicine(new Medicine("Insulin", 150.0, 20));
    }

    public void addMedicine(Medicine med) {
        medicines.put(med.getName(), med);
    }

    public Medicine getMedicine(String name) {
        return medicines.get(name);
    }

    public Set<String> getAllMedicineNames() {
        return medicines.keySet();
    }

    public boolean reduceStock(String name, int qty) {
        Medicine m = medicines.get(name);
        if (m == null) return false;
        return m.reduceStock(qty);
    }

    public void increaseStock(String name, int qty) {
        Medicine m = medicines.get(name);
        if (m != null) m.increaseStock(qty);
    }

    public Collection<Medicine> getAllMedicines() {
        return medicines.values();
    }
}

