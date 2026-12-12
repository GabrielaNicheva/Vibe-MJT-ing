package bg.sofia.uni.fmi.mjt.vibe.entity;

public record CapabilityGap(Capability capability, int unlockedPromptCount) {
    public CapabilityGap {
        if (capability == null) {
            throw new IllegalArgumentException("Capability cannot be null");
        }

        if (unlockedPromptCount < 0) {
            throw new IllegalArgumentException("Unlocked prompt count cannot be negative");
        }
    }

}
