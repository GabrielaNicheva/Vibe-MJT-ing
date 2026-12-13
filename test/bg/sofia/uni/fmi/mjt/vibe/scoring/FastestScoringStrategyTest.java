package bg.sofia.uni.fmi.mjt.vibe.scoring;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FastestScoringStrategyTest {

    private final FastestScoringStrategy strategy = new FastestScoringStrategy();

    private static final Model MODEL = new Model("model1", Set.of(Capability.CODING),
        BigDecimal.ONE, 1000, 4096, 0.8, 2);

    private static final Prompt PROMPT = new Prompt("prompt1", Set.of(Capability.CODING),
        100, BigDecimal.ONE, 200);

    @Test
    void score_whenModelIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> strategy.score(null, PROMPT),
            "Score should throw IllegalArgumentException when model is null");
    }

    @Test
    void score_whenPromptIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> strategy.score(MODEL, null),
            "Score should throw IllegalArgumentException when prompt is null");
    }

    @Test
    void score_whenLatencyIsOneThousand_returnsExpectedScore() {
        double result = strategy.score(MODEL, PROMPT);

        assertEquals(0.5, result, 0.000001,"Score should be 0.5 when model latency is 1000 milliseconds");
    }

    @Test
    void score_whenLatencyIsZero_returnsOne() {
        Model model = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ONE, 0, 4096, 0.8, 2);

        double result = strategy.score(model, PROMPT);

        assertEquals(1.0, result, 0.000001,"Score should be 1 when model latency is zero");
    }
}
