
package MedicalConnect.medicine;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medicines")
@CrossOrigin(origins = "http://localhost:5173")
public class MedicineController {

    @Autowired
    private MedicineRepository medicineRepository;

    @PostMapping("/add")
    public ResponseEntity<?> addMedicine(@RequestBody Medicine medicine) {

        if (medicine.getPatientId() == null ||
            medicine.getMedicineName() == null ||
            medicine.getMedicineName().isBlank() ||
            medicine.getDosage() == null ||
            medicine.getDosage().isBlank() ||
            medicine.getReminderTime() == null) {

            return ResponseEntity.badRequest()
                    .body("Please enter all medicine details.");
        }

        Medicine savedMedicine = medicineRepository.save(medicine);

        return ResponseEntity.ok(savedMedicine);
    }

    @GetMapping("/patient/{patientId}")
    public List<Medicine> getMedicines(@PathVariable Long patientId) {

        return medicineRepository.findByPatientId(patientId);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteMedicine(@PathVariable Long id) {

        if (!medicineRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        medicineRepository.deleteById(id);

        return ResponseEntity.ok("Medicine deleted successfully.");
    }
}
