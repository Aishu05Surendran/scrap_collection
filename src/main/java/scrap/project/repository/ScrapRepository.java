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
    List<Scrap> findByStatusIgnoreCase(String status);

    // Get scraps by collector ID and status (case-insensitive)
    List<Scrap> findByCollectorIdAndStatusIgnoreCase(Long collectorId, String status);

    // ✅ Add this helper to count completed scraps for a collector
    int countByCollectorIdAndStatusIgnoreCase(Long collectorId, String status);
}
