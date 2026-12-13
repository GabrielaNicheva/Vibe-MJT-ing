package bg.sofia.uni.fmi.mjt.vibe.entity;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BatchAssignmentTest {

    @Test
    void constructor_whenTotalScoreIsNegative_throwsIllegalArgumentException() {
        Map<String, String> assignments = Map.of("prompt1", "model1");
        List<String> unassigned = List.of("prompt2");

        assertThrows(IllegalArgumentException.class, () -> new BatchAssignment(assignments, unassigned, -1),
            "Constructor should throw IllegalArgumentException when total score is negative");
    }

    @Test
    void constructor_whenPromptToModelIsNull_throwsIllegalArgumentException() {
        List<String> unassigned = List.of("prompt1");

        assertThrows(IllegalArgumentException.class, () -> new BatchAssignment(null, unassigned, 10),
            "Constructor should throw IllegalArgumentException when prompt to model is null");
    }

    @Test
    void constructor_whenUnassignedPromptIdsAreNull_throwsIllegalArgumentException() {
        Map<String, String> assignments = Map.of("prompt1", "model1");

        assertThrows(IllegalArgumentException.class, () -> new BatchAssignment(assignments, null, 10),
            "Constructor should throw IllegalArgumentException when unassigned prompt ids are null");
    }

    @Test
    void constructor_whenPromptIdIsNull_throwsIllegalArgumentException() {
        Map<String, String> assignments = new HashMap<>();
        assignments.put(null, "model1");

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(assignments, List.of("prompt1"), 10),
            "Constructor should throw IllegalArgumentException when a prompt id is null");
    }

    @Test
    void constructor_whenPromptIdIsBlank_throwsIllegalArgumentException() {
        Map<String, String> assignments = Map.of("   ", "model1");

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(assignments, List.of("prompt1"), 10),
            "Constructor should throw IllegalArgumentException when a prompt id is blank");
    }

    @Test
    void constructor_whenModelIdIsNull_throwsIllegalArgumentException() {
        Map<String, String> assignments = new HashMap<>();
        assignments.put("prompt1", null);

        assertThrows(IllegalArgumentException.class, () -> new BatchAssignment(assignments, List.of("prompt1"), 10),
            "Constructor should throw IllegalArgumentException when a model id is null");
    }

    @Test
    void constructor_whenModelIdIsBlank_throwsIllegalArgumentException() {
        Map<String, String> assignments = Map.of("prompt1", "   ");

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(assignments, List.of("prompt1"), 10),
            "Constructor should throw IllegalArgumentException when a model id is blank");
    }

    @Test
    void constructor_whenUnassignedPromptIdIsNull_throwsIllegalArgumentException() {
        List<String> unassigned = new ArrayList<>();
        unassigned.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(Map.of("prompt1", "model1"), unassigned, 10),
            "Constructor should throw IllegalArgumentException when an unassigned prompt id is null");
    }

    @Test
    void constructor_whenUnassignedPromptIdIsBlank_throwsIllegalArgumentException() {
        List<String> unassigned = List.of("   ");

        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(Map.of("prompt1", "model1"), unassigned, 10),
            "Constructor should throw IllegalArgumentException when an unassigned prompt id is blank");
    }

    @Test
    void constructor_whenArgumentsAreValid_createsBatchAssignment() {
        Map<String, String> assignments = Map.of("prompt1", "model1");
        List<String> unassigned = List.of("prompt2");

        BatchAssignment result = new BatchAssignment(assignments, unassigned, 15);

        assertEquals(assignments, result.promptToModel(), "Batch assignment should contain the provided prompt-to-model mappings");
        assertEquals(unassigned, result.unassignedPromptIds(), "Batch assignment should contain the provided unassigned prompt ids");
        assertEquals(15, result.totalScore(), "Batch assignment should contain the provided total score");
    }

    @Test
    void constructor_whenTotalScoreIsZero_createsBatchAssignment() {
        BatchAssignment result = new BatchAssignment(Map.of(), List.of(), 0);

        assertEquals(0, result.totalScore(), "Constructor should accept a total score equal to zero");
    }

    @Test
    void constructor_whenInputCollectionsAreModified_doesNotChangeStoredCollections() {
        Map<String, String> assignments = new HashMap<>();
        assignments.put("prompt1", "model1");

        List<String> unassigned = new ArrayList<>();
        unassigned.add("prompt2");

        BatchAssignment result = new BatchAssignment(assignments, unassigned, 10);

        assignments.put("prompt3", "model2");
        unassigned.add("prompt4");

        assertEquals(Map.of("prompt1", "model1"), result.promptToModel(),
            "Modifying the original map should not change the stored assignments");
        assertEquals(List.of("prompt2"), result.unassignedPromptIds(),
            "Modifying the original list should not change the stored unassigned prompt ids");
    }

    @Test
    void promptToModel_whenMapIsModified_throwsUnsupportedOperationException() {
        BatchAssignment result = new BatchAssignment(
            Map.of("prompt1", "model1"), List.of(), 10);

        assertThrows(UnsupportedOperationException.class,
            () -> result.promptToModel().put("prompt2", "model2"),
            "Prompt-to-model map should not allow modifications");
    }

    @Test
    void unassignedPromptIds_whenListIsModified_throwsUnsupportedOperationException() {
        BatchAssignment result = new BatchAssignment(
            Map.of(), List.of("prompt1"), 10);

        assertThrows(UnsupportedOperationException.class,
            () -> result.unassignedPromptIds().add("prompt2"),
            "Unassigned prompt ids list should not allow modifications");
    }
}
