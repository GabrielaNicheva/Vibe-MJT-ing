
package bg.sofia.uni.fmi.mjt.vibe.comparators;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.PromptModelScore;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PromptModelScoreComparatorTest {

    private final PromptModelScoreComparator comparator = new PromptModelScoreComparator();

    private Model createModel(String id) {
        return new Model(id, Set.of(Capability.values()[0]), BigDecimal.ONE,100,2,0.2,1);
    }

    private Prompt createPrompt(String id) {
        return new Prompt(id, Set.of(Capability.values()[0]),100, BigDecimal.TEN,1000);
    }

    @Test
    void compare_whenScoresAreDifferent_sortsByDescendingScore() {
        PromptModelScore first = new PromptModelScore(createPrompt("prompt-A"), createModel("model-A"), 0.9);
        PromptModelScore second = new PromptModelScore(createPrompt("prompt-B"), createModel("model-B"), 0.5);

        assertTrue(comparator.compare(first, second) < 0,"Prompt model pair with higher score should come first");
    }

    @Test
    void compare_whenScoresAreEqual_sortsByPromptId() {
        PromptModelScore first = new PromptModelScore(createPrompt("prompt-A"), createModel("model-B"), 0.8);
        PromptModelScore second = new PromptModelScore(createPrompt("prompt-B"), createModel("model-A"), 0.8);

        assertTrue(comparator.compare(first, second) < 0,"Pair with smaller prompt ID should come first when scores are equal");
    }

    @Test
    void compare_whenScoresAndPromptIdsAreEqual_sortsByModelId() {
        PromptModelScore first = new PromptModelScore(createPrompt("prompt-A"), createModel("model-A"), 0.8);
        PromptModelScore second = new PromptModelScore(createPrompt("prompt-A"), createModel("model-B"), 0.8);

        assertTrue(comparator.compare(first, second) < 0, "Pair with smaller model ID should come first when scores and prompt IDs are equal");
    }

    @Test
    void compare_whenAllFieldsUsedForComparisonAreEqual_returnsZero() {
        PromptModelScore first = new PromptModelScore(createPrompt("prompt-A"), createModel("model-A"), 0.8);
        PromptModelScore second = new PromptModelScore(createPrompt("prompt-A"), createModel("model-A"), 0.8);

        assertEquals(0, comparator.compare(first, second), "Comparator should return zero when score, prompt ID and model ID are equal");
    }
}
