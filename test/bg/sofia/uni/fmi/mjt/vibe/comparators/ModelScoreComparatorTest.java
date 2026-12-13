package bg.sofia.uni.fmi.mjt.vibe.comparators;
import org.junit.jupiter.api.Test;
import java.util.AbstractMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ModelScoreComparatorTest {

    private final ModelScoreComparator comparator = new ModelScoreComparator();

    @Test
    void compare_whenScoresAreDifferent_sortsByDescendingScore() {
        Map.Entry<String, Double> first = Map.entry("model-A", 0.9);
        Map.Entry<String, Double> second = Map.entry("model-B", 0.5);

        assertTrue(comparator.compare(first, second) < 0,
            "Entry with higher score should come first");
    }

    @Test
    void compare_whenScoresAreEqual_sortsByModelId() {
        Map.Entry<String, Double> first = Map.entry("model-A", 0.8);
        Map.Entry<String, Double> second = Map.entry("model-B", 0.8);

        assertTrue(comparator.compare(first, second) < 0,
            "Entry with lexicographically smaller model ID should come first when scores are equal");
    }

    @Test
    void compare_whenScoresAndModelIdsAreEqual_returnsZero() {
        Map.Entry<String, Double> first = Map.entry("model-A", 0.8);
        Map.Entry<String, Double> second = Map.entry("model-A", 0.8);

        assertEquals(0, comparator.compare(first, second),
            "Comparator should return zero when both score and model ID are equal");
    }
}
