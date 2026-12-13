package bg.sofia.uni.fmi.mjt.vibe.scoring;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class BaseAbstractScoringStrategyTest {

    @Test
    void score_whenArgumentsAreValid_returnsCalculatedScore() {
        BaseAbstractScoringStrategy strategy = new BaseAbstractScoringStrategy() {
            @Override
            protected double calculateScore(Model model, Prompt prompt) {
                return 0.75;
            }
        };

        Model model = new Model("model1", Set.of(Capability.CODING),
            BigDecimal.ONE, 100, 4096, 0.8, 2);

        Prompt prompt = new Prompt("prompt1", Set.of(Capability.CODING),100, BigDecimal.ONE, 200);

        double result = strategy.score(model, prompt);

        assertEquals(0.75, result, 0.000001,"Score should return the value calculated by calculateScore");
    }
}
