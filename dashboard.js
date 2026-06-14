package scrap.project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import scrap.project.model.Collector;
import scrap.project.model.Scrap;
import scrap.project.repository.CollectorRepository;
import scrap.project.repository.ScrapRepository;

import java.util.List;

@Service
public class CollectorService {

    @Autowired
    private CollectorRepository collectorRepository;

    @Autowired
    private ScrapRepository scrapRepository;

    // ✅ Login
    public Collector login(String email, String password) {
        if (email == null || password == null) return null;

        return collectorRepository.findByEmail(email.trim())
                .filter(c -> c.getPassword() != null && c.getPassword().trim().equals(password.trim()))
                .orElse(null);
    }

    // ✅ Register or update collector
    public Collector save(Collector collector) {
        return collectorRepository.save(collector);
    }

    // ✅ Find collector by ID
    public Collector findById(Long id) {
        return collectorRepository.findById(id).orElse(null);
    }

    // ✅ Assign scrap to collector (accept request)
    public Scrap acceptScrap(Scrap scrap, Collector collector) {
        if (scrap == null || collector == null) return null;

        scrap.setCollector(collector);
        scrap.setStatus("ACCEPTED");

        // Reward collector based on scrap price
        int earnedPoints = (int) scrap.getPrice();
        collector.setCollectionPoints(collector.getCollectionPoints() + earnedPoints);

        collectorRepository.save(collector);
        return scrapRepository.save(scrap);
    }

    // ✅ All scraps assigned to this collector
    public List<Scrap> getAllScrapsForCollector(Collector collector) {
        if (collector == null) return List.of();
        return scrapRepository.findByCollectorId(collector.getId());
    }

    public List<Scrap> getPendingScraps() {
    return scrapRepository.findByStatusIgnoreCaseIn(List.of("PENDING", "ACCEPTED"));
    }

    // ✅ Completed scraps
    public List<Scrap> getCompletedScraps(Collector collector) {
        if (collector == null) return List.of();
        return scrapRepository.findByCollectorIdAndStatusIgnoreCase(collector.getId(), "COMPLETED");
    }

    // ✅ Count completed scraps by collector
    public int countCompletedScrapsByCollector(Collector collector) {
        return (int) getCompletedScraps(collector).size();
    }
}
