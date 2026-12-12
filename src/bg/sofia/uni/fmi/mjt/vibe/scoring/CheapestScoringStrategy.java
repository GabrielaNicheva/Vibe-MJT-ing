package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public class CheapestScoringStrategy extends BaseAbstractScoringStrategy {
    public CheapestScoringStrategy() {
        super();
    }

    @Override
    protected double calculateScore(Model model, Prompt prompt) {
        double score = 1.0 / (1.0 + model.costPerKToken().doubleValue());
        return score;
    }
}
