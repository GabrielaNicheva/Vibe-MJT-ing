package bg.sofia.uni.fmi.mjt.vibe.entity;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PromptTest {

    @Test
    void constructor_whenIdIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt(null, Set.of(Capability.CODING),100, BigDecimal.ONE, 100),
            "Constructor should throw IllegalArgumentException when id is null");
    }

    @Test
    void constructor_whenIdIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("   ", Set.of(Capability.CODING), 100, BigDecimal.ONE, 100),
            "Constructor should throw IllegalArgumentException when id is blank");
    }

    @Test
    void constructor_whenRequiredCapabilitiesAreNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("prompt1", null,100, BigDecimal.ONE, 100),
            "Constructor should throw IllegalArgumentException when required capabilities are null");
    }

    @Test
    void constructor_whenRequiredCapabilitiesAreEmpty_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("prompt1", Set.of(),100, BigDecimal.ONE, 100),
            "Constructor should throw IllegalArgumentException when required capabilities are empty");
    }

    @Test
    void constructor_whenRequiredCapabilitiesContainNullCapability_throwsIllegalArgumentException() {
        Set<Capability> capabilities = new HashSet<>();
        capabilities.add(null);
        capabilities.add(Capability.CODING);

        assertThrows(IllegalArgumentException.class, () -> new Prompt("prompt1", capabilities, 100, BigDecimal.ONE, 100),
            "Constructor should throw IllegalArgumentException when required capabilities contain null capability");
    }

    @Test
    void constructor_whenEstimatedTokensAreZero_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("prompt1", Set.of(Capability.CODING),0, BigDecimal.ONE, 100),
            "Constructor should throw IllegalArgumentException when estimated tokens are zero");
    }

    @Test
    void constructor_whenEstimatedTokensAreNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("prompt1", Set.of(Capability.CODING), -1, BigDecimal.ONE, 100),
            "Constructor should throw IllegalArgumentException when estimated tokens are negative");
    }

    @Test
    void constructor_whenMaxCostPerKTokenIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("prompt1", Set.of(Capability.CODING),100, null, 100),
            "Constructor should throw IllegalArgumentException when max cost per k token is null");
    }

    @Test
    void constructor_whenMaxCostPerKTokenIsLessThanZero_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("prompt1", Set.of(Capability.CODING),100, new BigDecimal("-0.01"), 100),
            "Constructor should throw IllegalArgumentException when max cost per k token is less than one");
    }

    @Test
    void constructor_whenMaxLatencyMillisIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Prompt("prompt1", Set.of(Capability.CODING), 100, BigDecimal.ONE, -1),
            "Constructor should throw IllegalArgumentException when max latency is negative");
    }

    @Test
    void constructor_whenArgumentsAreValid_createsPrompt() {
        Prompt result = new Prompt("prompt1", Set.of(Capability.CODING),
            100, new BigDecimal("2.50"), 200);

        assertEquals("prompt1", result.id(), "Prompt should contain the provided id");
        assertEquals(Set.of(Capability.CODING), result.requiredCapabilities(), "Prompt should contain the provided required capabilities");
        assertEquals(100, result.estimatedTokens(), "Prompt should contain the provided estimated tokens");
        assertEquals(new BigDecimal("2.50"), result.maxCostPerKToken(), "Prompt should contain the provided maximum cost per k token");
        assertEquals(200, result.maxLatencyMillis(), "Prompt should contain the provided maximum latency");
    }

    @Test
    void constructor_whenMaxCostPerKTokenIsOne_createsPrompt() {
        Prompt result = new Prompt("prompt1", Set.of(Capability.CODING),100, BigDecimal.ONE, 100);

        assertEquals(BigDecimal.ONE, result.maxCostPerKToken(),
            "Constructor should accept a maximum cost per k token equal to one");
    }

    @Test
    void constructor_whenInputCapabilitiesAreModified_doesNotChangeStoredCapabilities() {
        Set<Capability> capabilities = new HashSet<>();
        capabilities.add(Capability.CODING);

        Prompt result = new Prompt("prompt1", capabilities,100, BigDecimal.ONE, 100);

        capabilities.add(Capability.REASONING);

        assertEquals(Set.of(Capability.CODING), result.requiredCapabilities(),
            "Modifying the original capabilities set should not change prompt requirements");
    }

    @Test
    void requiredCapabilities_whenSetIsModified_throwsUnsupportedOperationException() {
        Prompt result = new Prompt("prompt1", Set.of(Capability.CODING),
            100, BigDecimal.ONE, 100);

        assertThrows(UnsupportedOperationException.class, () -> result.requiredCapabilities().add(Capability.REASONING),
            "Required capabilities should not allow modifications");
    }
}
