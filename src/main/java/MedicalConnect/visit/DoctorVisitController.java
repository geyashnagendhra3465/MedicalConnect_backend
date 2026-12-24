
package MedicalConnect.visit;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/visits")
@CrossOrigin(origins = "http://localhost:5173")
public class DoctorVisitController {

    private final DoctorVisitRepository visitRepository;

    public DoctorVisitController(DoctorVisitRepository visitRepository) {
        this.visitRepository = visitRepository;
    }

    @PostMapping("/mark-visited")
    public ResponseEntity<?> markVisited(
            @RequestBody DoctorVisit visit) {

        if (visit.getDoctorId() == null ||
            visit.getPatientId() == null ||
            visit.getPatientName() == null) {

            return ResponseEntity.badRequest().body(
                Map.of("message", "Doctor and patient details are required")
            );
        }

        DoctorVisit savedVisit = visitRepository.save(visit);

        return ResponseEntity.ok(
            Map.of(
                "message", "Patient marked as visited successfully!",
                "visitId", savedVisit.getId()
            )
        );
    }

    @GetMapping("/doctor/{doctorId}")
    public List<DoctorVisit> getDoctorVisits(
            @PathVariable String doctorId) {

        return visitRepository
                .findByDoctorIdOrderByVisitDateDesc(doctorId);
    }

    @GetMapping("/patient/{patientId}")
    public List<DoctorVisit> getPatientVisits(
            @PathVariable String patientId) {

        return visitRepository
                .findByPatientIdOrderByVisitDateDesc(patientId);
    }
}
