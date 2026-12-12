package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.Collections;
import java.util.List;

public record RoutingResult(Prompt prompt, Model chosenModel, double score, List<Model> alternatives) {
    public RoutingResult {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        if (chosenModel == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (score < 0 || score > 1) {
            throw new IllegalArgumentException("Score must be in range [0,1]");
        }

        if (alternatives == null) {
            throw new IllegalArgumentException("Alternatives cannot be null");
        }

        for (Model model : alternatives) {
            if (model == null) {
                throw new IllegalArgumentException(
                    "Alternatives cannot contain null");
            }
        }

        alternatives = List.copyOf(alternatives);
    }

    @Override
    public List<Model> alternatives() {
        return Collections.unmodifiableList(alternatives);
    }
}
