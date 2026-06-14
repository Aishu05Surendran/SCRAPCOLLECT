package scrap.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import scrap.project.dto.CollectorLoginRequest;
import scrap.project.dto.LoginResponse;
import scrap.project.model.Collector;
import scrap.project.service.CollectorService;
import scrap.project.service.ScrapService;


import java.util.Map;

@RestController
@RequestMapping("/api/collectors")
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:3000"})
public class CollectorController {

    @Autowired
    private CollectorService collectorService;

    @Autowired
    private ScrapService scrapService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody CollectorLoginRequest request) {
        Collector collector = collectorService.login(request.getEmail(), request.getPassword());
        if (collector != null) {
            return new LoginResponse(true, collector.getId(), "Login successful");
        } else {
            return new LoginResponse(false, null, "Incorrect email or password");
        }
    }

    // ✅ Collector Dashboard Summary
    @GetMapping("/{collectorId}/dashboard")
    public ResponseEntity<?> getCollectorDashboard(@PathVariable Long collectorId) {
        Collector collector = collectorService.findById(collectorId);
        if (collector == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Collector not found."));
        }

        int totalPickups = scrapService.countCompletedByCollector(collector);
        int ecoPoints = collector.getCollectionPoints();

        return ResponseEntity.ok(Map.of(
                "collectorName", collector.getName(),
                "totalPickups", totalPickups,
                "ecoPoints", ecoPoints
        ));
    }

    // ✅ Get Pending Scraps for Collector
    @GetMapping("/{collectorId}/pending")
    public ResponseEntity<?> getPendingScrapsForCollector(@PathVariable Long collectorId) {
        Collector collector = collectorService.findById(collectorId);
        if (collector == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Collector not found."));
        }
        return ResponseEntity.ok(collectorService.getPendingScraps());
    }

    // ✅ Get Completed Scraps (Collection History)
    @GetMapping("/{collectorId}/history")
    public ResponseEntity<?> getCollectorHistory(@PathVariable Long collectorId) {
        Collector collector = collectorService.findById(collectorId);
        if (collector == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Collector not found."));
        }
        return ResponseEntity.ok(scrapService.getCompletedScraps(collector));
    }

}