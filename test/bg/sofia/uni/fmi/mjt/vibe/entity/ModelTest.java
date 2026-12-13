package bg.sofia.uni.fmi.mjt.vibe.entity;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ModelTest {

    @Test
    void constructor_whenIdIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model(null, Set.of(Capability.CODING),
                BigDecimal.ONE, 100, 4096, 0.8, 1),
            "Constructor should throw IllegalArgumentException when id is null");
    }

    @Test
    void constructor_whenIdIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("   ", Set.of(Capability.CODING),
                BigDecimal.ONE, 100, 4096, 0.8, 1),
            "Constructor should throw IllegalArgumentException when id is blank");
    }

    @Test
    void constructor_whenCapabilitiesAreNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", null,
                BigDecimal.ONE, 100, 4096, 0.8, 1),
            "Constructor should throw IllegalArgumentException when capabilities are null");
    }

    @Test
    void constructor_whenCapabilitiesAreEmpty_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(),
                BigDecimal.ONE, 100, 4096, 0.8, 1),
            "Constructor should throw IllegalArgumentException when capabilities are empty");
    }

    @Test
    void constructor_whenCapabilitiesContainNull_throwsIllegalArgumentException() {
        Set<Capability> capabilities = new HashSet<>();
        capabilities.add(Capability.CODING);
        capabilities.add(null);

        assertThrows(IllegalArgumentException.class, () -> new Model("model1", capabilities,
                BigDecimal.ONE, 100, 4096, 0.8, 1),
            "Constructor should throw IllegalArgumentException when capabilities contain null");
    }

    @Test
    void constructor_whenCostPerKTokenIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(Capability.CODING),
                null, 100, 4096, 0.8, 1),
            "Constructor should throw IllegalArgumentException when cost per k token is null");
    }

    @Test
    void constructor_whenCostPerKTokenIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(Capability.CODING),
                new BigDecimal("-0.01"), 100, 4096, 0.8, 1),
            "Constructor should throw IllegalArgumentException when cost per k token is negative");
    }

    @Test
    void constructor_whenLatencyMillisIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(Capability.CODING),
                BigDecimal.ONE, -1, 4096, 0.8, 1),
            "Constructor should throw IllegalArgumentException when latency is negative");
    }

    @Test
    void constructor_whenContextWindowTokensIsZero_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(Capability.CODING),
                BigDecimal.ONE, 100, 0, 0.8, 1),
            "Constructor should throw IllegalArgumentException when context window is zero");
    }

    @Test
    void constructor_whenContextWindowTokensIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(Capability.CODING),
                BigDecimal.ONE, 100, -1, 0.8, 1),
            "Constructor should throw IllegalArgumentException when context window is negative");
    }

    @Test
    void constructor_whenQualityScoreIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(Capability.CODING),
                BigDecimal.ONE, 100, 4096, -0.1, 1),
            "Constructor should throw IllegalArgumentException when quality score is negative");
    }

    @Test
    void constructor_whenQualityScoreIsGreaterThanOne_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(Capability.CODING),
                BigDecimal.ONE, 100, 4096, 1.1, 1),
            "Constructor should throw IllegalArgumentException when quality score is greater than one");
    }

    @Test
    void constructor_whenCapacityIsZero_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(Capability.CODING),
                BigDecimal.ONE, 100, 4096, 0.8, 0),
            "Constructor should throw IllegalArgumentException when capacity is zero");
    }

    @Test
    void constructor_whenCapacityIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new Model("model1", Set.of(Capability.CODING),
                BigDecimal.ONE, 100, 4096, 0.8, -1),
            "Constructor should throw IllegalArgumentException when capacity is negative");
    }

    @Test
    void constructor_whenArgumentsAreValid_createsModel() {
        Model result = new Model("model1", Set.of(Capability.CODING), BigDecimal.ONE, 100, 4096, 0.8, 2);

        assertEquals("model1", result.id(), "Model should contain the provided id");
        assertEquals(Set.of(Capability.CODING), result.capabilities(), "Model should contain the provided capabilities");
        assertEquals(BigDecimal.ONE, result.costPerKToken(), "Model should contain the provided cost per k token");
        assertEquals(100, result.latencyMillis(), "Model should contain the provided latency");
        assertEquals(4096, result.contextWindowTokens(), "Model should contain the provided context window");
        assertEquals(0.8, result.qualityScore(), "Model should contain the provided quality score");
        assertEquals(2, result.capacity(), "Model should contain the provided capacity");
    }

    @Test
    void constructor_whenInputCapabilitiesAreModified_doesNotChangeStoredCapabilities() {
        Set<Capability> capabilities = new HashSet<>();
        capabilities.add(Capability.CODING);

        Model result = new Model("model1", capabilities, BigDecimal.ONE, 100, 4096, 0.8, 1);

        capabilities.add(Capability.REASONING);

        assertEquals(Set.of(Capability.CODING), result.capabilities(), "Modifying the original capabilities set should not change model capabilities");
    }

    @Test
    void capabilities_whenSetIsModified_throwsUnsupportedOperationException() {
        Model result = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ONE, 100, 4096, 0.8, 1);

        assertThrows(UnsupportedOperationException.class, () -> result.capabilities().add(Capability.REASONING),
            "Model capabilities should not allow modifications");
    }

    @Test
    void equals_whenModelsHaveSameId_returnsTrue() {
        Model first = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ONE, 100, 4096, 0.8, 1);

        Model second = new Model("model1", Set.of(Capability.REASONING),
            BigDecimal.TEN, 200, 8192, 0.9, 2);

        assertEquals(first, second,"Models with the same id should be considered equal");
    }

    @Test
    void equals_whenModelsHaveDifferentIds_returnsFalse() {
        Model first = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ONE, 100, 4096, 0.8, 1);

        Model second = new Model("model2", Set.of(Capability.CODING),
            BigDecimal.ONE, 100, 4096, 0.8, 1);

        assertNotEquals(first, second,"Models with different ids should not be considered equal");
    }

    @Test
    void hashCode_whenModelsHaveSameId_returnsSameHashCode() {
        Model first = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ONE, 100, 4096, 0.8, 1);

        Model second = new Model("model1", Set.of(Capability.REASONING),
            BigDecimal.TEN, 200, 8192, 0.9, 2);

        assertEquals(first.hashCode(), second.hashCode(),"Models with the same id should have the same hash code");
    }
}
