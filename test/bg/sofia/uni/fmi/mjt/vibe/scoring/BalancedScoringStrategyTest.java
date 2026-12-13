package bg.sofia.uni.fmi.mjt.vibe.scoring;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BalancedScoringStrategyTest {

    private final BalancedScoringStrategy strategy = new BalancedScoringStrategy();

    @Test
    void score_whenModelIsNull_throwsIllegalArgumentException() {
        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING),500, BigDecimal.ONE, 2000);

        assertThrows(IllegalArgumentException.class, () -> strategy.score(null, prompt),
            "Score should throw IllegalArgumentException when model is null");
    }

    @Test
    void score_whenPromptIsNull_throwsIllegalArgumentException() {
        Model model = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ONE, 1000, 2000, 0.8, 2);

        assertThrows(IllegalArgumentException.class, () -> strategy.score(model, null),
            "Score should throw IllegalArgumentException when prompt is null");
    }

    @Test
    void score_whenAllComponentsHaveExpectedValues_returnsExpectedScore() {
        Model model = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ONE, 1000, 2000, 0.8, 2);

        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING),500, BigDecimal.ONE, 2000);
        double result = strategy.score(model, prompt);

        assertEquals(0.69, result, 0.000001, "Score should be 0.69 when all scoring components have expected values");
    }

    @Test
    void score_whenContextWindowIsLimited_returnsExpectedScore() {
        Model model = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ONE, 1000, 500, 0.8, 2);

        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING),500, BigDecimal.ONE, 2000);
        double result = strategy.score(model, prompt);

        assertEquals(0.59, result, 0.000001,
            "Score should be 0.59 when headroom score is limited by context window");
    }

    @Test
    void score_whenAllPositiveFactorsAreMaximum_returnsOne() {
        Model model = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ZERO, 0, 2000, 1.0, 2);

        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING),500, BigDecimal.ONE, 2000);

        double result = strategy.score(model, prompt);

        assertEquals(1.0, result, 0.000001,"Score should be 1 when all scoring components are at their maximum");
    }
}
