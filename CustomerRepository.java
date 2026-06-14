package scrap.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import scrap.project.dto.ScrapResponse;
import scrap.project.model.Customer;
import scrap.project.model.Scrap;
import scrap.project.model.Collector;
import scrap.project.service.CustomerService;
import scrap.project.service.CollectorService;
import scrap.project.service.ScrapService;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/scrap")
@CrossOrigin(origins = "*")
public class ScrapController {

    @Autowired
    private ScrapService scrapService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CollectorService collectorService;

    // -------------------- DTO Conversion --------------------
    private ScrapResponse toDto(Scrap scrap) {
        ScrapResponse r = new ScrapResponse();
        r.setId(scrap.getId());
        r.setMaterialType(scrap.getMaterialType());
        r.setWeight(scrap.getWeight());
        r.setPrice(scrap.getPrice());
        r.setStatus(scrap.getStatus());
        r.setAddress(scrap.getAddress());
        r.setCity(scrap.getCity());
        r.setPincode(scrap.getPincode());
        r.setPhone(scrap.getPhone());

        if (scrap.getCustomer() != null) {
            r.setCustomerId(scrap.getCustomer().getId());
            r.setCustomerName(scrap.getCustomer().getName());
        }
        if (scrap.getCollector() != null) {
            r.setCollectorId(scrap.getCollector().getId());
            r.setCollectorName(scrap.getCollector().getName());
        }
        return r;
    }

    // -------------------- Submit Scrap (Customer) --------------------
    @PostMapping("/submit")
    public ResponseEntity<?> submitScrap(@RequestBody Map<String, Object> payload) {
        try {
            Object cIdObj = payload.get("customerId");
            if (cIdObj == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Customer ID is required."));
            }

            Long customerId = Long.parseLong(cIdObj.toString());
            Customer customer = customerService.getCustomerById(customerId);
            if (customer == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Customer not found."));
            }

            String address = Objects.toString(payload.get("address"), "");
            String city = Objects.toString(payload.get("city"), "");
            String pincode = Objects.toString(payload.get("pincode"), "");
            String phone = Objects.toString(payload.get("phone"), "");
            String materialType = Objects.toString(payload.get("materialType"), "Unknown");
            double weight = parseDoubleSafely(payload.get("weight"));
            double price = parseDoubleSafely(payload.get("price"));

            Scrap scrap = new Scrap();
            scrap.setCustomer(customer);
            scrap.setAddress(address);
            scrap.setCity(city);
            scrap.setPincode(pincode);
            scrap.setPhone(phone);
            scrap.setMaterialType(materialType);
            scrap.setWeight(weight);
            scrap.setPrice(price);
            scrap.setStatus("PENDING");
            scrap.setCollector(null);

            Scrap saved = scrapService.save(scrap);
            return ResponseEntity.ok(Map.of("success", true, "message", "Scrap submitted successfully!", "scrap", toDto(saved)));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }

    private double parseDoubleSafely(Object value) {
        try {
            return value == null ? 0.0 : Double.parseDouble(value.toString());
        } catch (Exception e) {
            return 0.0;
        }
    }

    // -------------------- Get All Scraps (Admin) --------------------
    @GetMapping
    public ResponseEntity<?> getAllScraps() {
        List<Scrap> list = scrapService.getAllScraps();
        return ResponseEntity.ok(list.stream().map(this::toDto).collect(Collectors.toList()));
    }

    // -------------------- Get Scraps by Customer --------------------
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getScrapsByCustomer(@PathVariable Long customerId) {
        Customer customer = customerService.getCustomerById(customerId);
        if (customer == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Customer not found."));
        }
        List<Scrap> list = scrapService.getScrapsByCustomer(customer);
        return ResponseEntity.ok(list.stream().map(this::toDto).collect(Collectors.toList()));
    }

    // -------------------- Get Scraps Assigned to Collector --------------------
    @GetMapping("/collector/{collectorId}/assigned")
    public ResponseEntity<?> getScrapsAssignedToCollector(@PathVariable Long collectorId) {
        Collector collector = collectorService.findById(collectorId);
        if (collector == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Collector not found."));
        }
        List<Scrap> list = scrapService.getScrapsByCollector(collector);
        return ResponseEntity.ok(list.stream().map(this::toDto).collect(Collectors.toList()));
    }

    // -------------------- Get All Pending Scraps (Visible to All Collectors) --------------------
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingScraps() {
        List<Scrap> pendingScraps = scrapService.getPendingScraps();
        return ResponseEntity.ok(pendingScraps.stream().map(this::toDto).collect(Collectors.toList()));
    }

    // -------------------- Collector Accepts Scrap --------------------
    @PostMapping("/accept/{scrapId}/collector/{collectorId}")
    public ResponseEntity<?> acceptScrap(@PathVariable Long scrapId, @PathVariable Long collectorId) {
        Collector collector = collectorService.findById(collectorId);
        if (collector == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Collector not found."));
        }

        Scrap updated = scrapService.acceptScrap(collector, scrapId);
        if (updated == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Scrap could not be accepted (maybe already accepted or not pending)."));
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "Scrap accepted successfully!", "scrap", toDto(updated)));
    }

    // -------------------- Collector Completes Scrap --------------------
    @PostMapping("/complete/{scrapId}/collector/{collectorId}")
    public ResponseEntity<?> completeScrap(@PathVariable Long scrapId, @PathVariable Long collectorId) {
        Scrap updated = scrapService.completeScrap(scrapId, collectorId);
        if (updated == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Scrap could not be completed (maybe not assigned to you)."));
        }
        return ResponseEntity.ok(Map.of("success", true, "message", "Scrap completed successfully!", "scrap", toDto(updated)));
    }

    // -------------------- Collector Dashboard --------------------
    @GetMapping("/collector/{collectorId}/dashboard")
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
}
