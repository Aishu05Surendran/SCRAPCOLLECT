package scrap.project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import scrap.project.model.Scrap;
import scrap.project.model.Customer;
import scrap.project.model.Collector;
import scrap.project.repository.ScrapRepository;
import scrap.project.repository.CollectorRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class ScrapService {

    @Autowired
    private ScrapRepository scrapRepository;

    @Autowired
    private CollectorRepository collectorRepository;

    // ---------------- SAVE SCRAP REQUEST ----------------
    public Scrap save(Scrap scrap) {
        if (scrap.getStatus() == null || scrap.getStatus().isEmpty()) {
            scrap.setStatus("PENDING");
        }
        // ensure collector is null when saving new pending scrap
        if ("PENDING".equalsIgnoreCase(scrap.getStatus())) {
            scrap.setCollector(null);
        }
        return scrapRepository.save(scrap);
    }

    // ---------------- GET ALL SCRAPS ----------------
    public List<Scrap> getAllScraps() {
        return scrapRepository.findAll();
    }

    // ---------------- GET SCRAPS BY CUSTOMER ----------------
    public List<Scrap> getScrapsByCustomer(Customer customer) {
        if (customer == null || customer.getId() == null) return Collections.emptyList();
        return scrapRepository.findByCustomerId(customer.getId());
    }

    // ---------------- GET SCRAPS BY COLLECTOR ----------------
    // these are scraps assigned to this collector (any status)
    public List<Scrap> getScrapsByCollector(Collector collector) {
        if (collector == null || collector.getId() == null) return Collections.emptyList();
        return scrapRepository.findByCollectorId(collector.getId());
    }

    // ---------------- GET PENDING (UNASSIGNED) SCRAPS ----------------
    // This will be called by collectors to see pending requests available to all collectors
    public List<Scrap> getUnassignedPendingScraps() {
        return scrapRepository.findByStatusIgnoreCaseAndCollectorIsNull("PENDING");
    }

    // ---------------- GET PENDING SCRAPS (all) ----------------
    public List<Scrap> getPendingScraps() {
        return scrapRepository.findByStatusIgnoreCaseIn(List.of("PENDING","ACCEPTED"));
    }

    // ---------------- GET COMPLETED SCRAPS FOR A COLLECTOR ----------------
    public List<Scrap> getCompletedScraps(Collector collector) {
        if (collector == null || collector.getId() == null) return Collections.emptyList();
        return scrapRepository.findByCollectorIdAndStatusIgnoreCase(collector.getId(), "COMPLETED");
    }

    // All unassigned scraps
    public List<Scrap> getAllPending() {
        return scrapRepository.findByStatusIgnoreCaseAndCollectorIsNull("PENDING");
    }

    // Pending + Accepted for a specific collector
    public List<Scrap> getPendingAndAcceptedByCollector(Collector collector) {
        return scrapRepository.findByStatusIgnoreCaseIn(List.of("PENDING", "ACCEPTED"))
                .stream()
                .filter(s -> s.getCollector() == null || 
                            (s.getCollector() != null && 
                            s.getCollector().getId().equals(collector.getId())))
                .toList();
    }


    // ---------------- ACCEPT SCRAP REQUEST ----------------
    public Scrap acceptScrap(Collector collector, Long scrapId) {
        if (collector == null || scrapId == null) return null;

        Optional<Scrap> scrapOpt = scrapRepository.findById(scrapId);
        if (scrapOpt.isEmpty()) return null;

        Scrap scrap = scrapOpt.get();

        // Only accept if it's currently PENDING and unassigned
        if (!"PENDING".equalsIgnoreCase(scrap.getStatus()) || scrap.getCollector() != null) {
            return null; // cannot accept if already accepted/completed or assigned
        }

        scrap.setCollector(collector);
        scrap.setStatus("ACCEPTED");

        // Reward collector (use price or other formula)
        int earnedPoints = (int) scrap.getPrice();
        collector.setCollectionPoints(collector.getCollectionPoints() + earnedPoints);
        collectorRepository.save(collector);

        return scrapRepository.save(scrap);
    }

    // ---------------- COMPLETE SCRAP ----------------
    public Scrap completeScrap(Long scrapId, Long actingCollectorId) {
        if (scrapId == null) return null;

        Optional<Scrap> scrapOpt = scrapRepository.findById(scrapId);
        if (scrapOpt.isEmpty()) return null;

        Scrap scrap = scrapOpt.get();

        // Only a scrap assigned to a collector can be completed
        if (scrap.getCollector() == null) {
            return null;
        }

        // Optional: ensure only assigned collector can mark complete.
        if (actingCollectorId != null && scrap.getCollector().getId() != null) {
            if (!scrap.getCollector().getId().equals(actingCollectorId)) {
                return null; // not allowed: different collector trying to complete
            }
        }

        scrap.setStatus("COMPLETED");
        return scrapRepository.save(scrap);
    }

    // simplified signature for backward-compatibility:
    public Scrap completeScrap(Long scrapId) {
        return completeScrap(scrapId, null);
    }

    // ---------------- GET SCRAP BY ID ----------------
    public Scrap getScrapById(Long scrapId) {
        return scrapRepository.findById(scrapId).orElse(null);
    }

    // ---------------- COUNT COMPLETED SCRAPS ----------------
    public int countCompletedByCollector(Collector collector) {
        if (collector == null || collector.getId() == null) return 0;
        return scrapRepository
                .findByCollectorIdAndStatusIgnoreCase(collector.getId(), "COMPLETED")
                .size();
    }
    

}
