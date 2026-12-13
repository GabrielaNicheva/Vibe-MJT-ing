
package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CapabilityGapAnalysisTest {

    private VibeOrchestrator orchestrator;
    private Capability missingCapability;
    private Capability anotherMissingCapability;

    private Model createModel(String id, Set<Capability> capabilities) {
        return new Model(id, capabilities, BigDecimal.ONE, 100, 1000, 0.8, 2);
    }

    private Prompt createPrompt(String id, Set<Capability> capabilities) {
        return new Prompt(id, capabilities, 500, BigDecimal.TEN, 500);
    }

    private Capability findCapabilityDifferentFrom(Capability excluded) {
        for (Capability capability : Capability.values()) {
            if (capability != excluded) {
                return capability;
            }
        }

        throw new IllegalStateException("At least two capability values are required for these tests");
    }

    private Capability findAnotherCapabilityDifferentFrom(Capability first) {
        for (Capability capability : Capability.values()) {
            if (capability != Capability.CODING && capability != first) {
                return capability;
            }
        }

        throw new IllegalStateException("At least three capability values are required for these tests");
    }

    @BeforeEach
    void setUp() {
        orchestrator = new VibeOrchestrator();
        missingCapability = findCapabilityDifferentFrom(Capability.CODING);
        anotherMissingCapability = findAnotherCapabilityDifferentFrom(missingCapability);
    }

    @Test
    void analyzeCapabilityGaps_whenPromptsIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.analyzeCapabilityGaps(null, 5),
            "Method should reject a null prompts list");
    }

    @Test
    void analyzeCapabilityGaps_whenLimitIsZero_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.analyzeCapabilityGaps(List.of(), 0),
            "Method should reject a zero limit");
    }

    @Test
    void analyzeCapabilityGaps_whenLimitIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> orchestrator.analyzeCapabilityGaps(List.of(), -1),
            "Method should reject a negative limit");
    }

    @Test
    void analyzeCapabilityGaps_whenPromptsContainNull_throwsIllegalArgumentException() {
        List<Prompt> prompts = Arrays.asList(createPrompt("prompt-1", Set.of(Capability.CODING)), null);

        assertThrows(IllegalArgumentException.class, () -> orchestrator.analyzeCapabilityGaps(prompts, 5),
            "Method should reject a prompts list containing null");
    }

    @Test
    void analyzeCapabilityGaps_whenPromptsIsEmpty_returnsEmptyList() {
        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(), 5);

        assertTrue(result.isEmpty(), "No capability gaps should be returned for an empty prompts list");
    }

    @Test
    void analyzeCapabilityGaps_whenPromptAlreadyHasEligibleModel_doesNotCountIt() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING)));
        Prompt prompt = createPrompt("prompt-1", Set.of(Capability.CODING));
        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(prompt), 5);

        assertTrue(result.isEmpty(), "A prompt that already has an eligible model should not be counted");
    }

    @Test
    void analyzeCapabilityGaps_whenExactlyOneCapabilityIsMissing_countsIt() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING)));
        Prompt prompt = createPrompt("prompt-1",Set.of(Capability.CODING, missingCapability));
        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(prompt), 5);

        assertEquals(1, result.size(), "One missing capability should produce one capability gap");
        assertEquals(missingCapability, result.getFirst().capability(), "The missing capability should be identified correctly");
        assertEquals(1, result.getFirst().unlockedPromptCount(), "The missing capability should unlock one prompt");
    }

    @Test
    void analyzeCapabilityGaps_whenMultipleCapabilitiesAreMissing_doesNotCountPrompt() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING)));
        Prompt prompt = createPrompt("prompt-1",Set.of(Capability.CODING, missingCapability,anotherMissingCapability));
        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(prompt), 5);

        assertTrue(result.isEmpty(), "A prompt requiring multiple missing capabilities should not be counted");
    }

    @Test
    void analyzeCapabilityGaps_whenModelDoesNotMeetOtherRequirements_doesNotCountCapability() {
        Model model = new Model("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 100, 100, 0.8, 2);
        orchestrator.registerModel(model);
        Prompt prompt = createPrompt("prompt-1", Set.of(Capability.CODING, missingCapability));
        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(prompt), 5);

        assertTrue(result.isEmpty(), "A missing capability should not be counted if the model fails other eligibility requirements");
    }

    @Test
    void analyzeCapabilityGaps_whenSeveralPromptsNeedSameCapability_countsAllOfThem() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING)));

        List<Prompt> prompts = List.of(createPrompt("prompt-1", Set.of(Capability.CODING, missingCapability)),
            createPrompt("prompt-2", Set.of(Capability.CODING, missingCapability)),
            createPrompt("prompt-3", Set.of(Capability.CODING, missingCapability)));

        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(prompts, 5);

        assertEquals(1, result.size(), "The same missing capability should produce only one gap entry");
        assertEquals(3, result.getFirst().unlockedPromptCount(), "The capability should count every prompt it can unlock");
    }

    @Test
    void analyzeCapabilityGaps_whenMultipleCapabilitiesHaveSameCount_sortsByEnumOrder() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING)));
        List<Prompt> prompts = List.of(createPrompt("prompt-1", Set.of(Capability.CODING, missingCapability)),
            createPrompt("prompt-2", Set.of(Capability.CODING, anotherMissingCapability)));
        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(prompts, 5);

        assertEquals(2, result.size(), "Both missing capabilities should be included");
        assertEquals(missingCapability, result.getFirst().capability(), "Capabilities with equal counts should be sorted by enum order");
        assertEquals(anotherMissingCapability, result.get(1).capability(), "The capability with the later enum ordinal should appear second");
    }

    @Test
    void analyzeCapabilityGaps_whenLimitIsSmallerThanResult_returnsOnlyLimitedEntries() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING)));
        List<Prompt> prompts = List.of(createPrompt("prompt-1", Set.of(Capability.CODING, missingCapability)),
                                createPrompt("prompt-2", Set.of(Capability.CODING, anotherMissingCapability)));
        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(prompts, 1);

        assertEquals(1, result.size(), "The returned list should contain at most the requested number of entries");
        assertEquals(missingCapability, result.getFirst().capability(), "The highest priority capability should be returned first");
    }

    @Test
    void analyzeCapabilityGaps_whenResultIsReturned_returnsUnmodifiableList() {
        orchestrator.registerModel(createModel("model-1", Set.of(Capability.CODING)));
        Prompt prompt = createPrompt("prompt-1", Set.of(Capability.CODING, missingCapability));
        List<CapabilityGap> result = orchestrator.analyzeCapabilityGaps(List.of(prompt), 5);

        assertThrows(UnsupportedOperationException.class, () -> result.add(new CapabilityGap(missingCapability, 10)),
            "The returned capability gaps list should be unmodifiable");
    }

}
