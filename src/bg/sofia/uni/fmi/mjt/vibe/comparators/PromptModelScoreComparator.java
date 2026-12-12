package bg.sofia.uni.fmi.mjt.vibe.comparators;

import bg.sofia.uni.fmi.mjt.vibe.entity.PromptModelScore;

import java.util.Comparator;

public class PromptModelScoreComparator implements Comparator<PromptModelScore> {
    @Override
    public int compare(PromptModelScore o1, PromptModelScore o2) {
        int scoreCmp = Double.compare(o2.score(), o1.score());

        if (scoreCmp != 0) {
            return scoreCmp;
        }

        int promptIdCmp = o1.prompt().id().compareTo(o2.prompt().id());

        if (promptIdCmp != 0) {
            return promptIdCmp;
        }

        return o1.model().id().compareTo(o2.model().id());
    }
}
