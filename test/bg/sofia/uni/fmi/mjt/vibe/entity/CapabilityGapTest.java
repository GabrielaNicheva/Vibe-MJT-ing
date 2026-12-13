package bg.sofia.uni.fmi.mjt.vibe.entity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CapabilityGapTest {

    @Test
    void constructor_whenCapabilityIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new CapabilityGap(null, 5),
            "Constructor should throw IllegalArgumentException when capability is null");
    }

    @Test
    void constructor_whenUnlockedPromptCountIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new CapabilityGap(Capability.CODING, -1),
            "Constructor should throw IllegalArgumentException when unlocked prompt count is negative");
    }

    @Test
    void constructor_whenUnlockedPromptCountIsZero_createsCapabilityGap() {
        CapabilityGap result = new CapabilityGap(Capability.CODING, 0);

        assertEquals(Capability.CODING, result.capability(), "Capability gap should contain the provided capability");
        assertEquals(0, result.unlockedPromptCount(), "Capability gap should accept an unlocked prompt count equal to zero");
    }

    @Test
    void constructor_whenArgumentsAreValid_createsCapabilityGap() {
        CapabilityGap result = new CapabilityGap(Capability.REASONING, 3);

        assertEquals(Capability.REASONING, result.capability(), "Capability gap should contain the provided capability");
        assertEquals(3, result.unlockedPromptCount(), "Capability gap should contain the provided unlocked prompt count");
    }
}
