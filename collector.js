package scrap.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import scrap.project.model.Scrap;

import java.util.List;

@Repository
public interface ScrapRepository extends JpaRepository<Scrap, Long> {

    // Get scraps by customer ID
    List<Scrap> findByCustomerId(Long customerId);

    // Get scraps by collector ID
    List<Scrap> findByCollectorId(Long collectorId);

    // Get scraps by status (case-insensitive)
    List<Scrap> findByStatusIgnoreCaseIn(List<String> statuses);

    // Get scraps by collector ID and status (case-insensitive)
    List<Scrap> findByCollectorIdAndStatusIgnoreCase(Long collectorId, String status);

    List<Scrap> findByStatus(String status);

    // Get scraps that are PENDING and have no collector assigned
    List<Scrap> findByStatusIgnoreCaseAndCollectorIsNull(String status);

    // Count helper
    int countByCollectorIdAndStatusIgnoreCase(Long collectorId, String status);
}
