package bg.sofia.uni.fmi.mjt.vibe.scoring;

import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

import static java.lang.Double.min;

public class BalancedScoringStrategy extends BaseAbstractScoringStrategy {
    private static final double COEFFICIENT_COST_SCORE = 0.3;
    private static final double COEFFICIENT_SPEED_SCORE = 0.2;
    private static final double COEFFICIENT_QUALITY_SCORE = 0.3;
    private static final double COEFFICIENT_HEADROOM_SCORE = 0.2;
    private static final double SPEED_SCORE_DIVISOR = 1000.0;

    public BalancedScoringStrategy() {
        super();
    }

    @Override
    protected double calculateScore(Model model, Prompt prompt) {
        double costScore     = 1.0 / (1.0 + model.costPerKToken().doubleValue());
        double speedScore    = 1.0 / (1.0 + model.latencyMillis() / SPEED_SCORE_DIVISOR);
        double qualityScore  = model.qualityScore();
        double headroomScore = min(1.0, model.contextWindowTokens() / (2.0 * prompt.estimatedTokens()));

        double vibeScore = COEFFICIENT_COST_SCORE * costScore + COEFFICIENT_SPEED_SCORE * speedScore
            + COEFFICIENT_QUALITY_SCORE * qualityScore + COEFFICIENT_HEADROOM_SCORE * headroomScore;

        return vibeScore;
    }
}
