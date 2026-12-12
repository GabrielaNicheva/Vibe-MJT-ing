package bg.sofia.uni.fmi.mjt.vibe.entity;

public record FleetStatistics(int totalModels, Capability mostCommonCapability, Capability mostDemandedCapability,
                              String cheapestModelId, double averageContextWindow) {

    public FleetStatistics {
        if (cheapestModelId != null && cheapestModelId.isBlank()) {
            throw new IllegalArgumentException("Cheapest model cannot be blank");
        }

        if (totalModels < 0) {
            throw new IllegalArgumentException("Total models must be a non negative number");
        }

        if (averageContextWindow < 0) {
            throw new IllegalArgumentException("Average context window cannot be a negative number");
        }
    }
}
