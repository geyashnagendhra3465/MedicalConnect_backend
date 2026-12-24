
package MedicalConnect.doctor;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "http://localhost:5173")
public class DoctorLoginController {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Doctor Login
    @PostMapping("/login")
    public ResponseEntity<?> loginDoctor(@RequestBody Doctor loginDetails) {

        Doctor doctor = doctorRepository.findByEmail(loginDetails.getEmail());

        if (doctor == null ||
            !passwordEncoder.matches(
                loginDetails.getPassword(),
                doctor.getPassword())) {

            return ResponseEntity.status(401)
                    .body(Map.of("message", "Invalid email or password!"));
        }

        // Make doctor available after login
        doctor.setAvailable(true);
        doctorRepository.save(doctor);

        return ResponseEntity.ok(Map.of(
                "message", "Doctor login successful!",
                "id", doctor.getId(),
                "name", doctor.getName(),
                "email", doctor.getEmail(),
                "phone", doctor.getPhone()
        ));
    }

    // Doctor Logout
    @PostMapping("/logout/{id}")
    public ResponseEntity<?> logoutDoctor(@PathVariable Long id) {

        Doctor doctor = doctorRepository.findById(id).orElse(null);

        if (doctor == null) {
            return ResponseEntity.notFound().build();
        }

        doctor.setAvailable(false);
        doctorRepository.save(doctor);

        return ResponseEntity.ok(
                Map.of("message", "Doctor logged out successfully!")
        );
    }

    // Get Available Doctors
    @GetMapping("/available")
    public List<Map<String, Object>> getAvailableDoctors() {

        return doctorRepository.findAll()
                .stream()
                .filter(Doctor::isAvailable)
                .map(doctor -> Map.<String, Object>of(
                        "id", doctor.getId(),
                        "name", doctor.getName(),
                        "email", doctor.getEmail(),
                        "phone", doctor.getPhone(),
                        "available", doctor.isAvailable()
                ))
                .toList();
    }
}
