package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BatchRoutingTest {

    private VibeOrchestrator orchestrator;
    private ScoringStrategy strategy;

    private Model createModel(String id, Set<Capability> capabilities, int capacity, double qualityScore) {
        return new Model(id, capabilities, BigDecimal.ONE, 100, 1000, qualityScore, capacity);
    }

    private Prompt createPrompt(String id) {
        return new Prompt(id, Set.of(Capability.CODING), 500, BigDecimal.TEN, 500);
    }

    @BeforeEach
    void setUp() {
        orchestrator = new VibeOrchestrator();

        strategy = new ScoringStrategy() {
            @Override
            public double score(Model model, Prompt prompt) {
                return model.qualityScore();
            }
        };
    }

    @Test
    void routeBatch_whenPromptsIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.routeBatch(null, strategy),
            "routeBatch should reject a null prompts list");
    }

    @Test
    void routeBatch_whenPromptsContainNull_throwsIllegalArgumentException() {
        List<Prompt> prompts = new ArrayList<>();
        prompts.add(new Prompt("prompt-1", Set.of(Capability.CODING), 500, BigDecimal.TEN, 500));
        prompts.add(null);

        assertThrows(IllegalArgumentException.class, () -> orchestrator.routeBatch(prompts, strategy),
            "routeBatch should reject a prompts list containing null");
    }

    @Test
    void routeBatch_whenStrategyIsNull_throwsIllegalArgumentException() {
        List<Prompt> prompts = List.of(createPrompt("prompt-1"), createPrompt("prompt-2"));

        assertThrows(IllegalArgumentException.class, () -> orchestrator.routeBatch(List.of(), null),
            "routeBatch should reject a null scoring strategy");
    }

    @Test
    void routeBatch_whenPromptsIsEmpty_returnsEmptyAssignment() {
        BatchAssignment result = orchestrator.routeBatch(List.of(), strategy);

        assertTrue(result.promptToModel().isEmpty(), "No prompt should be assigned when the input list is empty");
        assertTrue(result.unassignedPromptIds().isEmpty(), "There should be no unassigned prompts when the input list is empty");
        assertEquals(0.0, result.totalScore(), "The total score should be zero when no prompts are provided");
    }

    @Test
    void routeBatch_whenNoModelIsEligible_returnsAllPromptsAsUnassigned() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), 1, 0.8));

        Prompt prompt = new Prompt("prompt-1", Set.of(Capability.values()[1]),100, BigDecimal.TEN,500);

        BatchAssignment result = orchestrator.routeBatch(List.of(prompt), strategy);

        assertTrue(result.promptToModel().isEmpty(),"No prompt should be assigned when no model is eligible");
        assertEquals(List.of("prompt-1"), result.unassignedPromptIds(),"All prompts should be marked as unassigned");
        assertEquals(0.0, result.totalScore(),"The total score should be zero when no prompt is assigned");
    }

    @Test
    void routeBatch_whenOnePromptIsProvided_assignsItToHighestScoringModel() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), 2, 0.6));
        orchestrator.registerModel(createModel("model-2", Set.of(Capability.CODING), 2, 0.9));

        BatchAssignment result = orchestrator.routeBatch(List.of(createPrompt("prompt-1")), strategy);

        assertEquals("model-2", result.promptToModel().get("prompt-1"),"The prompt should be assigned to the model with the highest score");
        assertTrue(result.unassignedPromptIds().isEmpty(),"The prompt should not remain unassigned");
        assertEquals(0.9, result.totalScore(),"The total score should equal the score of the assigned pair");
    }

    @Test
    void routeBatch_whenModelCapacityIsExceeded_leavesRemainingPromptsUnassigned() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), 1, 0.9));
        List<Prompt> prompts = List.of(createPrompt("prompt-1"), createPrompt("prompt-2"));
        BatchAssignment result = orchestrator.routeBatch(prompts, strategy);

        assertEquals(1, result.promptToModel().size(),"The model should receive no more prompts than its capacity");
        assertEquals(List.of("prompt-2"), result.unassignedPromptIds(),"The prompt that could not be assigned should remain unassigned");
        assertEquals(0.9, result.totalScore(),"The total score should include only the assigned prompt");
    }

    @Test
    void routeBatch_whenMultipleModelsAreAvailable_respectsEachModelCapacity() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), 1, 0.9));
        orchestrator.registerModel(createModel("model-2", Set.of(Capability.CODING), 2, 0.7));
        List<Prompt> prompts = List.of(createPrompt("prompt-1"), createPrompt("prompt-2"), createPrompt("prompt-3"));
        BatchAssignment result = orchestrator.routeBatch(prompts, strategy);

        int model1Count = 0;
        int model2Count = 0;
        for (String assignedModelId : result.promptToModel().values()) {
            if ("model-1".equals(assignedModelId)) {
                model1Count++;
            } else if ("model-2".equals(assignedModelId)) {
                model2Count++;
            }
        }

        assertEquals(3, result.promptToModel().size(),"All prompts should be assigned when total capacity is sufficient");
        assertEquals(1, model1Count,"The first model should not exceed its capacity");
        assertEquals(2, model2Count,"The second model should not exceed its capacity");
        assertTrue(result.unassignedPromptIds().isEmpty(),"No prompts should remain unassigned when capacity is sufficient");
    }

    @Test
    void routeBatch_whenCalledMultipleTimes_resetsModelCapacity() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), 1, 0.9));

        BatchAssignment firstResult = orchestrator.routeBatch(List.of(createPrompt("prompt-1")), strategy);

        BatchAssignment secondResult = orchestrator.routeBatch(List.of(createPrompt("prompt-2")), strategy);

        assertEquals(1, firstResult.promptToModel().size(),"The first call should assign its prompt");
        assertEquals(1, secondResult.promptToModel().size(),"The second call should have a fresh capacity allocation");
    }
}
