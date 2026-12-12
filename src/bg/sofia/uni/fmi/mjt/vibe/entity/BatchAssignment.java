package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public record BatchAssignment(Map<String, String> promptToModel,
                              List<String> unassignedPromptIds, double totalScore) {
    public BatchAssignment {
        if (totalScore < 0) {
            throw new IllegalArgumentException("Total score cannot be megative");
        }

        if (promptToModel == null) {
            throw new IllegalArgumentException("Prompt to model cannot be null");
        }

        if (unassignedPromptIds == null) {
            throw new IllegalArgumentException("Unassigned prompt ids cannot be null");
        }

        for (Map.Entry<String, String> entry : promptToModel.entrySet()) {
            if (entry.getKey() == null || entry.getKey().isBlank()) {
                throw new IllegalArgumentException("Prompt id cannot be null or empty");
            }

            if (entry.getValue() == null || entry.getValue().isBlank()) {
                throw new IllegalArgumentException("Model id cannot be null or empty");
            }
        }

        for (String id : unassignedPromptIds) {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("Prompt id in unassigned prompt ids cannot be null or blank");
            }
        }

        promptToModel = Map.copyOf(promptToModel);
        unassignedPromptIds = List.copyOf(unassignedPromptIds);
    }

    @Override
    public Map<String, String> promptToModel() {
        return Collections.unmodifiableMap(promptToModel);
    }

    @Override
    public List<String> unassignedPromptIds() {
        return Collections.unmodifiableList(unassignedPromptIds);
    }
}
