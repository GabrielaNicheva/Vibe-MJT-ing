
package bg.sofia.uni.fmi.mjt.vibe.comparators;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CapabilityGapComparatorTest {

    private final CapabilityGapComparator comparator = new CapabilityGapComparator();

    @Test
    void compare_whenUnlockedPromptCountsDifferent_sortsByDescendingCount() {
        Capability capability = Capability.values()[0];

        CapabilityGap first = new CapabilityGap(capability, 5);
        CapabilityGap second = new CapabilityGap(capability, 2);

        assertTrue(comparator.compare(first, second) < 0, "Capability gap with more unlocked prompts should come first");
    }

    @Test
    void compare_whenUnlockedPromptCountsAreEqual_sortsByCapabilityOrdinal() {
        Capability firstCapability = Capability.values()[0];
        Capability secondCapability = Capability.values()[1];

        CapabilityGap first = new CapabilityGap(firstCapability, 3);
        CapabilityGap second = new CapabilityGap(secondCapability, 3);

        assertTrue(comparator.compare(first, second) < 0,
            "Capability with smaller ordinal should come first when counts are equal");
    }

    @Test
    void compare_whenBothFieldsAreEqual_returnsZero() {
        Capability capability = Capability.values()[0];

        CapabilityGap first = new CapabilityGap(capability, 3);
        CapabilityGap second = new CapabilityGap(capability, 3);

        assertEquals(0, comparator.compare(first, second),
            "Comparator should return zero when both capability and unlocked prompt count are equal");
    }
}
