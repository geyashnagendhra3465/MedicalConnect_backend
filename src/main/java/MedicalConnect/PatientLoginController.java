
package MedicalConnect;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "http://localhost:5173")
public class PatientLoginController {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Patient loginDetails) {

        Patient patient = patientRepository.findByEmail(loginDetails.getEmail());

        if (patient == null ||
            !passwordEncoder.matches(
                loginDetails.getPassword(),
                patient.getPassword())) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Invalid email or password!"));
        }

        Map<String, Object> patientData = Map.of(
                "id", patient.getId(),
                "name", patient.getName(),
                "email", patient.getEmail(),
                "phone", patient.getPhone()
        );

        return ResponseEntity.ok(patientData);
    }
}
