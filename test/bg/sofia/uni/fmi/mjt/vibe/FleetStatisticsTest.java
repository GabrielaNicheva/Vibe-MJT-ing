package bg.sofia.uni.fmi.mjt.vibe;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class FleetStatisticsTest {

    private VibeOrchestrator orchestrator;

    private Model createModel(String id, Set<Capability> capabilities, BigDecimal cost, int contextWindow) {
        return new Model(id, capabilities, cost, 100, contextWindow, 0.8, 2);
    }

    private Prompt createPrompt(String id) {
        return createPrompt(id, Set.of(Capability.CODING));
    }

    private Prompt createPrompt(String id, Set<Capability> capabilities) {
        return new Prompt(id, capabilities, 500, BigDecimal.TEN, 500);
    }

    @BeforeEach
    void setUp() {
        orchestrator = new VibeOrchestrator();
    }

    @Test
    void getFleetStatistics_whenObservedPromptsIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.getFleetStatistics(null),
            "getFleetStatistics should reject a null observed prompts list");
    }

    @Test
    void getFleetStatistics_whenObservedPromptsContainNull_throwsIllegalArgumentException() {
        List<Prompt> prompts = new ArrayList<>(0);
        prompts.add(createPrompt("prompt-1"));
        prompts.add(null);

        assertThrows(IllegalArgumentException.class, () -> orchestrator.getFleetStatistics(prompts),
            "getFleetStatistics should reject a list containing null prompts");
    }

    @Test
    void getFleetStatistics_whenFleetIsEmpty_returnsEmptyFleetStatistics() {
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals(0, result.totalModels(), "The total model count should be zero for an empty fleet");
        assertNull(result.mostCommonCapability(), "There should be no most common capability when the fleet is empty");
        assertNull(result.mostDemandedCapability(), "There should be no most demanded capability when no prompts are observed");
        assertNull(result.cheapestModelId(), "There should be no cheapest model when the fleet is empty");
        assertEquals(0.0, result.averageContextWindow(), "The average context window should be zero for an empty fleet");
    }

    @Test
    void getFleetStatistics_whenObservedPromptsAreEmpty_returnsNullMostDemandedCapability() {
        orchestrator.registerModel(createModel( "model-1", Set.of(Capability.CODING), BigDecimal.ONE, 1000));
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals(1, result.totalModels(), "The total model count should include the registered model");
        assertEquals(Capability.CODING, result.mostCommonCapability(), "The most common capability should be calculated from the fleet");
        assertNull(result.mostDemandedCapability(), "The most demanded capability should be null when no prompts are observed");
    }

    @Test
    void getFleetStatistics_whenModelsAreRegistered_returnsCorrectModelCount() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 1000));
        orchestrator.registerModel(createModel("model-2", Set.of(Capability.MULTILINGUAL), BigDecimal.TEN, 2000));
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals(2, result.totalModels(),"The total model count should equal the number of registered models");
    }

    @Test
    void getFleetStatistics_whenCapabilitiesHaveDifferentFrequencies_returnsMostCommonCapability() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 1000));
        orchestrator.registerModel(createModel("model-2", Set.of(Capability.CODING, Capability.MULTILINGUAL), BigDecimal.TEN, 2000));
        orchestrator.registerModel(createModel("model-3", Set.of(Capability.MULTILINGUAL), BigDecimal.ONE, 1500));
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals(Capability.CODING, result.mostCommonCapability(),"The most common capability should be the one supported by the most models");
    }

    @Test
    void getFleetStatistics_whenCapabilitiesHaveEqualFrequencies_usesLowestOrdinal() {
        Capability firstCapability = Capability.values()[0];
        Capability secondCapability = Capability.values()[1];

        orchestrator.registerModel(createModel("model-1", Set.of(firstCapability), BigDecimal.ONE, 1000));
        orchestrator.registerModel(createModel("model-2", Set.of(secondCapability), BigDecimal.ONE, 1000));

        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals(firstCapability, result.mostCommonCapability(),"Capabilities with equal frequencies should be ordered by enum ordinal");
    }

    @Test
    void getFleetStatistics_whenCapabilitiesHaveDifferentDemand_returnsMostDemandedCapability() {
        List<Prompt> prompts = List.of(
            createPrompt("prompt-1", Set.of(Capability.CODING)),
            createPrompt("prompt-2", Set.of(Capability.CODING)),
            createPrompt("prompt-3", Set.of(Capability.CODING)),
            createPrompt("prompt-4", Set.of(Capability.MULTILINGUAL))
        );
        FleetStatistics result = orchestrator.getFleetStatistics(prompts);

        assertEquals(Capability.CODING, result.mostDemandedCapability(), "The most demanded capability should be the one required by the most prompts");
    }

    @Test
    void getFleetStatistics_whenCapabilitiesHaveEqualDemand_usesLowestOrdinal() {
        Capability firstCapability = Capability.values()[0];
        Capability secondCapability = Capability.values()[1];
        List<Prompt> prompts = List.of(
            createPrompt("prompt-1", Set.of(firstCapability)),
            createPrompt("prompt-2", Set.of(secondCapability))
        );
        FleetStatistics result = orchestrator.getFleetStatistics(prompts);

        assertEquals(firstCapability, result.mostDemandedCapability(), "Capabilities with equal demand should be ordered by enum ordinal");
    }

    @Test
    void getFleetStatistics_whenSameCapabilityAppearsInMultiplePrompts_countsEveryOccurrence() {
        List<Prompt> prompts = List.of(
            createPrompt("prompt-1", Set.of(Capability.CODING)),
            createPrompt("prompt-2", Set.of(Capability.CODING)),
            createPrompt("prompt-3", Set.of(Capability.CODING, Capability.MULTILINGUAL))
        );
        FleetStatistics result = orchestrator.getFleetStatistics(prompts);

        assertEquals(Capability.CODING, result.mostDemandedCapability(),
            "A capability should be counted once for every prompt that requires it");
    }

    @Test
    void getFleetStatistics_whenModelsHaveDifferentCosts_returnsCheapestModelId() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), BigDecimal.TEN, 1000));
        orchestrator.registerModel(createModel("model-2", Set.of(Capability.CODING), BigDecimal.ONE, 1000));
        orchestrator.registerModel(createModel("model-3", Set.of(Capability.CODING), BigDecimal.valueOf(5), 1000));
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals("model-2", result.cheapestModelId(), "The cheapest model ID should belong to the model with the lowest cost");
    }

    @Test
    void getFleetStatistics_whenModelsHaveEqualCosts_returnsSmallestId() {
        orchestrator.registerModel(createModel("model-b", Set.of(Capability.CODING), BigDecimal.ONE, 1000));
        orchestrator.registerModel(createModel("model-a", Set.of(Capability.CODING), BigDecimal.ONE, 1000));
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals("model-a", result.cheapestModelId(),"Models with equal costs should be ordered by lexicographically smaller ID");
    }

    @Test
    void getFleetStatistics_whenModelsHaveDifferentContextWindows_returnsAverageContextWindow() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 1000));
        orchestrator.registerModel(createModel("model-2", Set.of(Capability.CODING), BigDecimal.ONE, 2000));
        orchestrator.registerModel(createModel("model-3", Set.of(Capability.CODING), BigDecimal.ONE, 3000));
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals(2000.0, result.averageContextWindow(),"The average context window should be the arithmetic mean of all model context windows");
    }

    @Test
    void getFleetStatistics_whenOnlyOneModelIsRegistered_returnsItsContextWindowAsAverage() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 4096));
        FleetStatistics result = orchestrator.getFleetStatistics(List.of());

        assertEquals(4096.0, result.averageContextWindow(),"The average context window should equal the only model's context window");
    }
}
