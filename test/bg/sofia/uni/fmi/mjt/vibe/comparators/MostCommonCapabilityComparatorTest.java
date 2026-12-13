
package bg.sofia.uni.fmi.mjt.vibe.comparators;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import org.junit.jupiter.api.Test;

import java.util.AbstractMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MostCommonCapabilityComparatorTest {

    private final MostCommonCapabilityComparator comparator = new MostCommonCapabilityComparator();

    @Test
    void compare_whenCountsAreDifferent_sortsByDescendingCount() {
        Map.Entry<Capability, Integer> first = Map.entry(Capability.values()[0], 10);
        Map.Entry<Capability, Integer> second = Map.entry(Capability.values()[1], 4);

        assertTrue(comparator.compare(first, second) < 0,
            "Capability with higher occurrence count should come first");
    }

    @Test
    void compare_whenCountsAreEqual_sortsByCapabilityOrdinal() {
        Map.Entry<Capability, Integer> first = Map.entry(Capability.values()[0], 5);
        Map.Entry<Capability, Integer> second = Map.entry(Capability.values()[1], 5);

        assertTrue(comparator.compare(first, second) < 0,
            "Capability with smaller ordinal should come first when counts are equal");
    }

    @Test
    void compare_whenCapabilitiesAndCountsAreEqual_returnsZero() {
        Capability capability = Capability.values()[0];

        Map.Entry<Capability, Integer> first = Map.entry(capability, 5);
        Map.Entry<Capability, Integer> second = Map.entry(capability, 5);

        assertEquals(0, comparator.compare(first, second),
            "Comparator should return zero when both capability and count are equal");
    }
}
