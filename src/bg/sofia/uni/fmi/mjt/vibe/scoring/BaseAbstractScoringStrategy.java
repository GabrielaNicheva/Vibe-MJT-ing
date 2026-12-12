package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public abstract class BaseAbstractScoringStrategy implements ScoringStrategy {
    public BaseAbstractScoringStrategy() {

    }

    @Override
    public double score(Model model, Prompt prompt) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        return calculateScore(model, prompt);
    }

    protected abstract double calculateScore(Model model, Prompt prompt);
}
