package scrap.project.controller;

public class CollectorDashboardResponse {
    private String collectorName;
    private int totalPickups;
    private int ecoPoints;

    public CollectorDashboardResponse() {}

    public CollectorDashboardResponse(String collectorName, int totalPickups, int ecoPoints) {
        this.collectorName = collectorName;
        this.totalPickups = totalPickups;
        this.ecoPoints = ecoPoints;
    }

    public String getCollectorName() { return collectorName; }
    public void setCollectorName(String collectorName) { this.collectorName = collectorName; }

    public int getTotalPickups() { return totalPickups; }
    public void setTotalPickups(int totalPickups) { this.totalPickups = totalPickups; }

    public int getEcoPoints() { return ecoPoints; }
    public void setEcoPoints(int ecoPoints) { this.ecoPoints = ecoPoints; }
}
