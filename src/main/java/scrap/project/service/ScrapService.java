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
    public List<Scrap> getScrapsByCollector(Collector collector) {
        if (collector == null || collector.getId() == null) return Collections.emptyList();
        return scrapRepository.findByCollectorId(collector.getId());
    }

    // ---------------- GET PENDING SCRAPS ----------------
    public List<Scrap> getPendingScraps() {
        return scrapRepository.findByStatusIgnoreCase("PENDING");
    }

    // ---------------- GET COMPLETED SCRAPS FOR A COLLECTOR ----------------
    public List<Scrap> getCompletedScraps(Collector collector) {
        if (collector == null || collector.getId() == null) return Collections.emptyList();
        return scrapRepository.findByCollectorIdAndStatusIgnoreCase(collector.getId(), "COMPLETED");
    }

    // ---------------- ACCEPT SCRAP REQUEST ----------------
    public Scrap acceptScrap(Collector collector, Long scrapId) {
        if (collector == null || scrapId == null) return null;

        Optional<Scrap> scrapOpt = scrapRepository.findById(scrapId);
        if (scrapOpt.isEmpty()) return null;

        Scrap scrap = scrapOpt.get();
        scrap.setCollector(collector);
        scrap.setStatus("ACCEPTED");

        // Reward collector
        int earnedPoints = (int) scrap.getPrice();
        collector.setCollectionPoints(collector.getCollectionPoints() + earnedPoints);
        collectorRepository.save(collector);

        return scrapRepository.save(scrap);
    }

    // ---------------- COMPLETE SCRAP ----------------
    public Scrap completeScrap(Long scrapId) {
        if (scrapId == null) return null;

        Optional<Scrap> scrapOpt = scrapRepository.findById(scrapId);
        if (scrapOpt.isEmpty()) return null;

        Scrap scrap = scrapOpt.get();
        scrap.setStatus("COMPLETED");
        return scrapRepository.save(scrap);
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
