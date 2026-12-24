
package MedicalConnect.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:5173")
public class MedicalReportController {

    @Autowired
    private MedicalReportRepository reportRepository;

    private final Path uploadDirectory =
            Paths.get("uploads", "reports").toAbsolutePath().normalize();

    // Upload PDF report
    @PostMapping("/upload")
    public ResponseEntity<?> uploadReport(
            @RequestParam("file") MultipartFile file,
            @RequestParam("patientId") Long patientId) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("Please select a PDF file.");
            }

            String originalName = file.getOriginalFilename();

            if (originalName == null ||
                    !originalName.toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest()
                        .body("Only PDF files are allowed.");
            }

            Files.createDirectories(uploadDirectory);

            String storedName = UUID.randomUUID() + ".pdf";

            Path destination = uploadDirectory.resolve(storedName);

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            MedicalReport report = new MedicalReport();

            report.setPatientId(patientId);
            report.setFileName(originalName);
            report.setStoredFileName(storedName);
            report.setFilePath(destination.toString());
            report.setUploadedAt(LocalDateTime.now());

            MedicalReport savedReport =
                    reportRepository.save(report);

            return ResponseEntity.ok(savedReport);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to upload report."
            );
        }
    }

    // Get reports for a patient
    @GetMapping("/patient/{patientId}")
    public List<MedicalReport> getPatientReports(
            @PathVariable Long patientId) {

        return reportRepository.findByPatientId(patientId);
    }

    // Download report
    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadReport(
            @PathVariable Long id) {

        MedicalReport report = reportRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Report not found."
                ));

        try {
            Path filePath = Paths.get(report.getFilePath());

            if (!Files.exists(filePath)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "PDF file not found."
                );
            }

            byte[] fileData = Files.readAllBytes(filePath);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" +
                            report.getFileName().replace("\"", "") + "\""
                    )
                    .body(fileData);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to download report."
            );
        }
    }
}
