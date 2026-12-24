
package MedicalConnect.emergency;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/emergency")
@CrossOrigin(origins = "http://localhost:5173")
public class EmergencyController {

    private final EmergencyRepository emergencyRepository;

    public EmergencyController(EmergencyRepository emergencyRepository) {
        this.emergencyRepository = emergencyRepository;
    }

    @PostMapping("/request")
    public ResponseEntity<?> sendEmergencyRequest(
            @RequestBody EmergencyRequest request) {

        if (request.getPatientName() == null ||
            request.getPhone() == null ||
            request.getMessage() == null) {

            return ResponseEntity.badRequest().body(
                Map.of("message", "Please provide all emergency details")
            );
        }

        EmergencyRequest savedRequest =
                emergencyRepository.save(request);

        return ResponseEntity.ok(
            Map.of(
                "message", "Emergency request sent successfully!",
                "requestId", savedRequest.getId()
            )
        );
    }

    // Get pending emergency requests only
    @GetMapping("/requests")
    public List<EmergencyRequest> getEmergencyRequests() {

        return emergencyRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(request ->
                    "PENDING".equals(request.getStatus()))
                .toList();
    }

    // Update emergency request after doctor confirms visit
    @PutMapping("/visited/{id}")
    public ResponseEntity<?> markEmergencyVisited(
            @PathVariable Long id) {

        EmergencyRequest request =
                emergencyRepository.findById(id).orElse(null);

        if (request == null) {
            return ResponseEntity.notFound().build();
        }

        request.setStatus("VISITED");
        emergencyRepository.save(request);

        return ResponseEntity.ok(
            Map.of("message", "Emergency request marked as visited")
        );
    }
}
