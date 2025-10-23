package scrap.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import scrap.project.model.Customer;
import scrap.project.model.Scrap;
import scrap.project.model.Collector;
import scrap.project.service.CustomerService;
import scrap.project.service.CollectorService;
import scrap.project.service.ScrapService;

import java.util.*;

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

    // ✅ 1. Submit new scrap request (Customer)
    @PostMapping("/submit")
    public ResponseEntity<?> submitScrap(@RequestBody Map<String, Object> payload) {
        try {
            // --- Validate Customer ---
            Object cIdObj = payload.get("customerId");
            if (cIdObj == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Customer ID is required."
                ));
            }

            Long customerId = Long.parseLong(cIdObj.toString());
            Customer customer = customerService.getCustomerById(customerId);
            if (customer == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Customer not found."
                ));
            }

            // --- Extract Scrap Fields ---
            String address = Objects.toString(payload.get("address"), "");
            String city = Objects.toString(payload.get("city"), "");
            String pincode = Objects.toString(payload.get("pincode"), "");
            String phone = Objects.toString(payload.get("phone"), "");
            String materialType = Objects.toString(payload.get("materialType"), "Unknown");

            double weight = parseDoubleSafely(payload.get("weight"));
            double price = parseDoubleSafely(payload.get("price"));

            // --- Create Scrap Object ---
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

            // --- Save Scrap ---
            Scrap saved = scrapService.save(scrap);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Scrap submitted successfully!",
                    "scrap", saved
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "Error submitting scrap: " + e.getMessage()
            ));
        }
    }

    private double parseDoubleSafely(Object value) {
        try {
            return value == null ? 0.0 : Double.parseDouble(value.toString());
        } catch (Exception e) {
            return 0.0;
        }
    }

    // ✅ 2. Get all scraps
    @GetMapping
    public ResponseEntity<?> getAllScraps() {
        return ResponseEntity.ok(scrapService.getAllScraps());
    }

    // ✅ 3. Get scraps by customer
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getScrapsByCustomer(@PathVariable Long customerId) {
        Customer customer = customerService.getCustomerById(customerId);
        if (customer == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Customer not found."));
        }
        return ResponseEntity.ok(scrapService.getScrapsByCustomer(customer));
    }

    // ✅ 4. Get scraps assigned to collector
    @GetMapping("/collector/{collectorId}")
    public ResponseEntity<?> getScrapsForCollector(@PathVariable Long collectorId) {
        Collector collector = collectorService.findById(collectorId);
        if (collector == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Collector not found."));
        }
        return ResponseEntity.ok(scrapService.getScrapsByCollector(collector));
    }

    // ✅ 5. Get all pending scraps
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingScraps() {
        List<Scrap> pending = scrapService.getPendingScraps();
        return ResponseEntity.ok(pending);
    }

    // ✅ 6. Collector accepts scrap
    @PostMapping("/accept/{scrapId}/collector/{collectorId}")
    public ResponseEntity<?> acceptScrap(@PathVariable Long scrapId, @PathVariable Long collectorId) {
        Collector collector = collectorService.findById(collectorId);
        if (collector == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Collector not found."));
        }

        Scrap updated = scrapService.acceptScrap(collector, scrapId);
        if (updated == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Scrap not found."));
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "Scrap accepted successfully!", "scrap", updated));
    }

    // ✅ 7. Collector completes scrap collection
    @PostMapping("/complete/{scrapId}")
    public ResponseEntity<?> completeScrap(@PathVariable Long scrapId) {
        Scrap updated = scrapService.completeScrap(scrapId);
        if (updated == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Scrap not found."));
        }
        return ResponseEntity.ok(Map.of("success", true, "message", "Scrap marked as completed.", "scrap", updated));
    }

    // ✅ 8. Collector dashboard summary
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
