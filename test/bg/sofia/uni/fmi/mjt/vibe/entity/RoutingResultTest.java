package bg.sofia.uni.fmi.mjt.vibe.entity;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RoutingResultTest {

    private static final Prompt PROMPT = new Prompt("prompt1", Set.of(Capability.CODING),
        100, BigDecimal.ONE, 100);

    private static final Model MODEL = new Model("model1", Set.of(Capability.CODING),
        BigDecimal.ONE, 100, 4096, 0.8, 1);

    @Test
    void constructor_whenPromptIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new RoutingResult(null, MODEL, 0.8, List.of()),
            "Constructor should throw IllegalArgumentException when prompt is null");
    }

    @Test
    void constructor_whenChosenModelIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new RoutingResult(PROMPT, null, 0.8, List.of()),
            "Constructor should throw IllegalArgumentException when chosen model is null");
    }

    @Test
    void constructor_whenScoreIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new RoutingResult(PROMPT, MODEL, -0.1, List.of()),
            "Constructor should throw IllegalArgumentException when score is negative");
    }

    @Test
    void constructor_whenScoreIsGreaterThanOne_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new RoutingResult(PROMPT, MODEL, 1.1, List.of()),
            "Constructor should throw IllegalArgumentException when score is greater than one");
    }

    @Test
    void constructor_whenAlternativesAreNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new RoutingResult(PROMPT, MODEL, 0.8, null),
            "Constructor should throw IllegalArgumentException when alternatives are null");
    }

    @Test
    void constructor_whenAlternativesContainNull_throwsIllegalArgumentException() {
        List<Model> alternatives = new ArrayList<>();
        alternatives.add(MODEL);
        alternatives.add(null);

        assertThrows(IllegalArgumentException.class, () -> new RoutingResult(PROMPT, MODEL, 0.8, alternatives),
            "Constructor should throw IllegalArgumentException when alternatives contain null");
    }

    @Test
    void constructor_whenArgumentsAreValid_createsRoutingResult() {
        Model alternative = new Model("model2", Set.of(Capability.CODING), BigDecimal.TEN, 200, 8192, 0.9, 2);

        RoutingResult result = new RoutingResult(PROMPT, MODEL, 0.8, List.of(alternative));

        assertEquals(PROMPT, result.prompt(),"Routing result should contain the provided prompt");
        assertEquals(MODEL, result.chosenModel(),"Routing result should contain the chosen model");
        assertEquals(0.8, result.score(),"Routing result should contain the provided score");
        assertEquals(List.of(alternative), result.alternatives(),"Routing result should contain the provided alternatives");
    }

    @Test
    void constructor_whenAlternativesAreEmpty_createsRoutingResult() {
        RoutingResult result = new RoutingResult(PROMPT, MODEL, 0.8, List.of());

        assertEquals(List.of(), result.alternatives(),
            "Routing result should accept an empty alternatives list");
    }

    @Test
    void constructor_whenInputAlternativesAreModified_doesNotChangeStoredAlternatives() {
        Model alternative = new Model("model2", Set.of(Capability.CODING),
            BigDecimal.TEN, 200, 8192, 0.9, 2);

        List<Model> alternatives = new ArrayList<>();
        alternatives.add(alternative);

        RoutingResult result = new RoutingResult(PROMPT, MODEL, 0.8, alternatives);
        alternatives.clear();

        assertEquals(List.of(alternative), result.alternatives(),"Modifying the original alternatives list should not change stored alternatives");
    }

    @Test
    void alternatives_whenListIsModified_throwsUnsupportedOperationException() {
        RoutingResult result = new RoutingResult(PROMPT, MODEL, 0.8, List.of());

        assertThrows(UnsupportedOperationException.class, () -> result.alternatives().add(MODEL), "Alternatives list should not allow modifications");
    }
}
