
package MedicalConnect.emergency;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmergencyRepository
        extends JpaRepository<EmergencyRequest, Long> {

    List<EmergencyRequest> findAllByOrderByCreatedAtDesc();

}
