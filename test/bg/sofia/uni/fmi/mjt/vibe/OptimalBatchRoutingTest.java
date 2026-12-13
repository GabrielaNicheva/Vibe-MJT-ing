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

class OptimalBatchRoutingTest {

    private VibeOrchestrator orchestrator;

    private Model createModel(String id, int capacity) {
        return new Model(id, Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000, 0.8, capacity);
    }

    private Prompt createPrompt(String id) {
        return new Prompt(id, Set.of(Capability.CODING), 500, BigDecimal.TEN, 500);
    }

    private ScoringStrategy createStrategy() {
        return new ScoringStrategy() {
            @Override
            public double score(Model model, Prompt prompt) {
                return model.qualityScore();
            }
        };
    }

    @BeforeEach
    void setUp() {
        orchestrator = new VibeOrchestrator();
    }

    @Test
    void routeBatchOptimal_whenPromptsIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.routeBatchOptimal(null, createStrategy()),
            "routeBatchOptimal should reject a null prompts list");
    }

    @Test
    void routeBatchOptimal_whenPromptsContainNull_throwsIllegalArgumentException() {
        List<Prompt> prompts = new ArrayList<>();
        prompts.add(createPrompt("prompt-1"));
        prompts.add(null);

        assertThrows(IllegalArgumentException.class, () -> orchestrator.routeBatchOptimal(prompts, createStrategy()),
            "routeBatchOptimal should reject a prompts list containing null");
    }

    @Test
    void routeBatchOptimal_whenStrategyIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.routeBatchOptimal(List.of(), null),
            "routeBatchOptimal should reject a null scoring strategy");
    }

    @Test
    void routeBatchOptimal_whenPromptsIsEmpty_returnsEmptyAssignment() {
        BatchAssignment result = orchestrator.routeBatchOptimal( List.of(), createStrategy());

        assertTrue(result.promptToModel().isEmpty(), "No prompt should be assigned when the input list is empty");
        assertTrue(result.unassignedPromptIds().isEmpty(), "There should be no unassigned prompts when the input list is empty");
        assertEquals(0.0, result.totalScore(), "The total score should be zero when no prompts are provided");
    }

    @Test
    void routeBatchOptimal_whenNoModelIsEligible_returnsAllPromptsAsUnassigned() {
        orchestrator.registerModel(createModel("model-1", 1));
        Prompt prompt = new Prompt("prompt-1",  Set.of(Capability.AUDIO),100, BigDecimal.TEN,500);
        BatchAssignment result = orchestrator.routeBatchOptimal(List.of(prompt), createStrategy());

        assertTrue(result.promptToModel().isEmpty(),"No prompt should be assigned when no model is eligible");
        assertEquals(List.of("prompt-1"), result.unassignedPromptIds(),"All prompts should be marked as unassigned");
        assertEquals(0.0, result.totalScore(),"The total score should be zero when no prompt is assigned");
    }

    @Test
    void routeBatchOptimal_whenOnePromptIsProvided_assignsHighestScoringModel() {
        orchestrator.registerModel(createModel("model-1", 1));
        orchestrator.registerModel(createModel("model-2", 1));

        ScoringStrategy strategy = new ScoringStrategy() {
            @Override
            public double score(Model model, Prompt prompt) {
                if (model.id().equals("model-1")) {
                    return 0.6;
                }
                return 0.9;
            }
        };

        BatchAssignment result = orchestrator.routeBatchOptimal(List.of(createPrompt("prompt-1")), strategy);

        assertEquals("model-2", result.promptToModel().get("prompt-1"),"The prompt should be assigned to the highest scoring model");
        assertEquals(0.9, result.totalScore(),"The total score should equal the highest available score");
    }

    @Test
    void routeBatchOptimal_whenGreedyAssignmentIsSuboptimal_findsBetterAssignment() {
        orchestrator.registerModel(createModel("model-1", 1));
        orchestrator.registerModel(createModel("model-2", 1));

        ScoringStrategy strategy = new ScoringStrategy() {
            @Override
            public double score(Model model, Prompt prompt) {
                if (prompt.id().equals("prompt-1") && model.id().equals("model-1")) {
                    return 1.0;
                }

                if (prompt.id().equals("prompt-1") && model.id().equals("model-2")) {
                    return 0.9;
                }

                if (prompt.id().equals("prompt-2") && model.id().equals("model-1")) {
                    return 0.9;
                }

                return 0.0;
            }
        };

        List<Prompt> prompts = List.of(createPrompt("prompt-1"), createPrompt("prompt-2")
        );

        BatchAssignment result = orchestrator.routeBatchOptimal(prompts, strategy);

        assertEquals("model-2", result.promptToModel().get("prompt-1"),"The first prompt should be assigned to the second model");
        assertEquals("model-1", result.promptToModel().get("prompt-2"),"The second prompt should be assigned to the first model");
        assertEquals(1.8, result.totalScore(),"The algorithm should find the globally optimal total score");
        assertTrue(result.unassignedPromptIds().isEmpty(),"Both prompts should be assigned in the optimal solution");
    }

    @Test
    void routeBatchOptimal_whenCapacityIsInsufficient_assignsBestPossiblePrompts() {
        orchestrator.registerModel(createModel("model-1", 1));

        ScoringStrategy strategy = new ScoringStrategy() {
            @Override
            public double score(Model model, Prompt prompt) {
                if (prompt.id().equals("prompt-1")) {
                    return 0.9;
                }
                return 0.7;
            }
        };

        List<Prompt> prompts = List.of(createPrompt("prompt-1"), createPrompt("prompt-2"));

        BatchAssignment result = orchestrator.routeBatchOptimal(prompts, strategy);

        assertEquals(1, result.promptToModel().size(),"The model should not exceed its capacity");
        assertEquals("model-1", result.promptToModel().get("prompt-1"),"The prompt with the higher score should be assigned");
        assertEquals(List.of("prompt-2"), result.unassignedPromptIds(), "The lower scoring prompt should remain unassigned");
        assertEquals(0.9, result.totalScore(),"The total score should include only the assigned prompt");
    }
}
