package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class FastestScoringStrategy extends BaseAbstractScoringStrategy {
    private static final double DIVISOR = 1000;

    @Override
    protected double calculateScore(Model model, Prompt prompt) {
        double score = 1.0 / (1.0 + model.latencyMillis() / DIVISOR);
        return score;
    }
}
