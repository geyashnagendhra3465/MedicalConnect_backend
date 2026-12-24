
package MedicalConnect.report;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicalReportRepository
        extends JpaRepository<MedicalReport, Long> {

    List<MedicalReport> findByPatientId(Long patientId);
}
