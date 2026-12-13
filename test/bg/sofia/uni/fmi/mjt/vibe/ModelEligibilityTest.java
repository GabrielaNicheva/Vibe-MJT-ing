
package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelEligibilityTest {

    private VibeOrchestratorAPI vibeOrchestrator;

    @BeforeEach
    void setUp() {
        vibeOrchestrator = new VibeOrchestrator();
    }

    private Model createModel(String id, Set<Capability> capabilities, BigDecimal cost, int latency, int contextWindow) {
        return new Model(id, capabilities, cost, latency, contextWindow, 0.8, 2);
    }

    private Prompt createPrompt(Set<Capability> capabilities, int estimatedTokens, BigDecimal maxCost, int maxLatency) {
        return new Prompt("prompt-1", capabilities, estimatedTokens, maxCost, maxLatency);
    }

    @Test
    void findEligibleModels_whenPromptIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> vibeOrchestrator.findEligibleModels(null),
            "Finding eligible models should throw IllegalArgumentException when prompt is null");
    }

    @Test
    void findEligibleModels_whenAllRequirementsAreSatisfied_returnsEligibleModels() {
        Model model = createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000);
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 500, BigDecimal.TEN, 200);

        vibeOrchestrator.registerModel(model);

        List<Model> result = vibeOrchestrator.findEligibleModels(prompt);

        assertEquals(List.of(model), result, "Models satisfying all prompt requirements should be returned");
    }

    @Test
    void findEligibleModels_whenModelDoesNotSupportRequiredCapability_excludesModel() {
        Capability unsupportedCapability = Capability.FUNCTION_CALLING;

        Model model = createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000);
        Prompt prompt = createPrompt(Set.of(unsupportedCapability), 500, BigDecimal.TEN, 200);

        vibeOrchestrator.registerModel(model);
        List<Model> result = vibeOrchestrator.findEligibleModels(prompt);

        assertEquals(List.of(), result, "Models missing a required capability should not be returned");
    }

    @Test
    void findEligibleModels_whenContextWindowIsTooSmall_excludesModel() {
        Model model = createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 100, 400);
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 500, BigDecimal.TEN, 200);

        vibeOrchestrator.registerModel(model);
        List<Model> result = vibeOrchestrator.findEligibleModels(prompt);

        assertEquals(List.of(), result, "Models with context window smaller than estimated prompt tokens should be excluded");
    }

    @Test
    void findEligibleModels_whenCostIsTooHigh_excludesModel() {
        Model model = createModel("model-1", Set.of(Capability.CODING), BigDecimal.TEN, 100, 1000);
        Prompt prompt = createPrompt(Set.of(Capability.CODING),500, BigDecimal.ONE, 200);

        vibeOrchestrator.registerModel(model);
        List<Model> result = vibeOrchestrator.findEligibleModels(prompt);

        assertEquals(List.of(), result,"Models whose cost exceeds the maximum allowed cost should be excluded");
    }

    @Test
    void findEligibleModels_whenLatencyIsTooHigh_excludesModel() {
        Model model = createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 300, 1000);
        Prompt prompt = createPrompt(Set.of(Capability.CODING),500, BigDecimal.TEN, 200);

        vibeOrchestrator.registerModel(model);
        List<Model> result = vibeOrchestrator.findEligibleModels(prompt);

        assertEquals(List.of(), result,"Models whose latency exceeds the maximum allowed latency should be excluded");
    }

    @Test
    void findEligibleModels_whenRequirementsAreExactlyAtLimits_returnsModel() {
        Model model = createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 200, 500);
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 500, BigDecimal.ONE, 200);

        vibeOrchestrator.registerModel(model);
        List<Model> result = vibeOrchestrator.findEligibleModels(prompt);

        assertEquals(List.of(model), result,"Models meeting all requirements exactly at their limits should be eligible");
    }

    @Test
    void findEligibleModels_whenMultipleModelsAreEligible_sortsThemById() {
        Model modelA = createModel("model-A", Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000);
        Model modelB = createModel("model-B", Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000);
        Model modelC = createModel("model-C", Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000);

        Prompt prompt = createPrompt(Set.of(Capability.CODING),500, BigDecimal.TEN, 200);

        vibeOrchestrator.registerModel(modelA);
        vibeOrchestrator.registerModel(modelB);
        vibeOrchestrator.registerModel(modelC);

        List<Model> result = vibeOrchestrator.findEligibleModels(prompt);

        assertEquals(List.of(modelA, modelB, modelC), result, "Eligible models should be sorted by their IDs in ascending order");
    }

    @Test
    void findEligibleModels_whenReturnedListIsModified_throwsUnsupportedOperationException() {
        Model model = createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000);
        Prompt prompt = createPrompt(Set.of(Capability.CODING), 500, BigDecimal.TEN, 200);

        vibeOrchestrator.registerModel(model);

        List<Model> result = vibeOrchestrator.findEligibleModels(prompt);

        assertThrows(UnsupportedOperationException.class,
            () -> result.add(createModel("model-2", Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000)),
            "Returned eligible models list should not allow modifications");
    }
}
