package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelRoutingTest {

    private VibeOrchestratorAPI vibeOrchestrator;
    private Prompt prompt;
    private ScoringStrategy strategy;

    @BeforeEach
    void setUp() {
        vibeOrchestrator = new VibeOrchestrator();

        prompt = new Prompt("prompt-1", Set.of(Capability.CODING),500, BigDecimal.TEN, 500);

        strategy = new ScoringStrategy() {
            @Override
            public double score(Model model, Prompt prompt) {
                return model.qualityScore();
            }
        };
    }

    private Model createModel(String id, double qualityScore) {
        return new Model(id, Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000, qualityScore, 2);
    }

    @Test
    void route_whenPromptIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> vibeOrchestrator.route(null, strategy),
            "Routing should throw IllegalArgumentException when prompt is null");
    }

    @Test
    void route_whenStrategyIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> vibeOrchestrator.route(prompt, null),
            "Routing should throw IllegalArgumentException when strategy is null");
    }

    @Test
    void route_whenNoEligibleModelsExist_throwsNoEligibleModelException() {
        Model model = new Model("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 100, 1000, 0.8, 2);
        Prompt promptWithUnsupportedCapability = new Prompt("prompt-2", Set.of(Capability.AUDIO),500, BigDecimal.TEN, 500);

        vibeOrchestrator.registerModel(model);

        assertThrows(NoEligibleModelException.class, () -> vibeOrchestrator.route(promptWithUnsupportedCapability, strategy),
            "Routing should throw NoEligibleModelException when no eligible models exist");
    }

    @Test
    void route_whenOneEligibleModelExists_returnsThatModel() {
        Model model = createModel("model-1", 0.8);
        vibeOrchestrator.registerModel(model);

        RoutingResult result = vibeOrchestrator.route(prompt, strategy);

        assertEquals(prompt, result.prompt(), "Routing result should contain the requested prompt");
        assertEquals(model, result.chosenModel(), "The only eligible model should be selected");
        assertEquals(0.8, result.score(), "Routing result should contain the selected model's score");
        assertEquals(List.of(), result.alternatives(), "Routing result should have no alternatives when only one model is eligible");
    }

    @Test
    void route_whenMultipleModelsExist_selectsModelWithHighestScore() {
        Model lowerScoreModel = createModel("model-1", 0.6);
        Model higherScoreModel = createModel("model-2", 0.9);

        vibeOrchestrator.registerModel(lowerScoreModel);
        vibeOrchestrator.registerModel(higherScoreModel);

        RoutingResult result = vibeOrchestrator.route(prompt, strategy);

        assertEquals(higherScoreModel, result.chosenModel(), "Model with the highest score should be selected");
        assertEquals(0.9, result.score(), "Routing result should contain the highest score");
        assertEquals(List.of(lowerScoreModel), result.alternatives(), "Routing result should have alternative - the lowest scroing mdoel");
    }

    @Test
    void route_whenMultipleModelsExist_sortsAlternativesByDescendingScore() {
        Model modelA = createModel("model-A", 0.7);
        Model modelB = createModel("model-B", 0.9);
        Model modelC = createModel("model-C", 0.8);

        vibeOrchestrator.registerModel(modelA);
        vibeOrchestrator.registerModel(modelB);
        vibeOrchestrator.registerModel(modelC);

        RoutingResult result = vibeOrchestrator.route(prompt, strategy);

        assertEquals(modelB, result.chosenModel(), "Model with the highest score should be selected");
        assertEquals(List.of(modelC, modelA), result.alternatives(), "Alternative models should be sorted by descending score");
    }

    @Test
    void route_whenScoresAreEqual_selectsModelWithSmallerId() {
        Model modelA = createModel("model-A", 0.8);
        Model modelB = createModel("model-B", 0.8);

        vibeOrchestrator.registerModel(modelA);
        vibeOrchestrator.registerModel(modelB);

        RoutingResult result = vibeOrchestrator.route(prompt, strategy);

        assertEquals(modelA, result.chosenModel(), "Model with smaller ID should be selected when scores are equal");
        assertEquals(List.of(modelB), result.alternatives(),"Remaining models should appear in the alternatives list");
    }
}
