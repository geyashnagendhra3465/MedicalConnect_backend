
package MedicalConnect.visit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorVisitRepository
        extends JpaRepository<DoctorVisit, Long> {

    List<DoctorVisit> findByDoctorIdOrderByVisitDateDesc(String doctorId);

    List<DoctorVisit> findByPatientIdOrderByVisitDateDesc(String patientId);
}
