package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;

public record Model(String id, Set<Capability> capabilities, BigDecimal costPerKToken,
                    int latencyMillis, int contextWindowTokens, double qualityScore, int capacity) {
    public Model {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id cannot be null or blank");
        }

        if (capabilities == null || capabilities.isEmpty()) {
            throw new IllegalArgumentException("Capabilities must not be empty or null");
        }

        if (costPerKToken == null || costPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cost per token must be a non negative number");
        }

        if (latencyMillis < 0) {
            throw new IllegalArgumentException("Latency millis must be a non negative number");
        }

        if (contextWindowTokens <= 0) {
            throw new IllegalArgumentException("Context window tokens must be a positive number");
        }

        if (qualityScore < 0 || qualityScore > 1) {
            throw new IllegalArgumentException("Quality score must be in [0, 1]");
        }

        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be >= 1");
        }

        for (Capability capability : capabilities) {
            if (capability == null) {
                throw new IllegalArgumentException("Capabilities cannot contain null");
            }
        }

        capabilities = Set.copyOf(capabilities);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Model model = (Model) o;
        return Objects.equals(id, model.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public Set<Capability> capabilities() {
        return Collections.unmodifiableSet(capabilities);
    }
}
