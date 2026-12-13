package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Set;

public record Prompt(String id, Set<Capability> requiredCapabilities, int estimatedTokens,
                     BigDecimal maxCostPerKToken, int maxLatencyMillis) {
    public Prompt {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id cannot be null or blank");
        }

        if (requiredCapabilities == null || requiredCapabilities.isEmpty()) {
            throw new IllegalArgumentException("Required capabilities must not be empty or null");
        }

        if (estimatedTokens <= 0) {
            throw new IllegalArgumentException("Estimated tokens must be a positive number");
        }

        if (maxCostPerKToken == null || maxCostPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Max cost per k token must be non negative number");
        }

        if (maxLatencyMillis < 0) {
            throw new IllegalArgumentException("Max latency millis must be a non negative number");
        }

        for (Capability capability : requiredCapabilities) {
            if (capability == null) {
                throw new IllegalArgumentException("Required capabilities cannot contain null");
            }
        }

        requiredCapabilities = Set.copyOf(requiredCapabilities);
    }

    @Override
    public Set<Capability> requiredCapabilities() {
        return Collections.unmodifiableSet(requiredCapabilities);
    }
}
