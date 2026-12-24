
package MedicalConnect.doctor;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "http://localhost:5173")
public class DoctorRegisterController {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> registerDoctor(@RequestBody Doctor doctor) {

        if (doctorRepository.existsByEmail(doctor.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email already registered!"));
        }

        if (doctor.getName() == null || doctor.getName().isBlank()
                || doctor.getEmail() == null || doctor.getEmail().isBlank()
                || doctor.getPhone() == null || doctor.getPhone().isBlank()
                || doctor.getPassword() == null || doctor.getPassword().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please fill all fields."));
        }

        doctor.setPassword(passwordEncoder.encode(doctor.getPassword()));

        Doctor savedDoctor = doctorRepository.save(doctor);

        return ResponseEntity.ok(Map.of(
                "message", "Doctor registered successfully!",
                "id", savedDoctor.getId(),
                "name", savedDoctor.getName(),
                "email", savedDoctor.getEmail()
        )); 
    }
}
