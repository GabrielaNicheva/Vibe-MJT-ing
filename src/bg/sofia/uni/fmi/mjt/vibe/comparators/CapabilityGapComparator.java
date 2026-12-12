package bg.sofia.uni.fmi.mjt.vibe.comparators;

import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;

import java.util.Comparator;

public class CapabilityGapComparator implements Comparator<CapabilityGap> {

    @Override
    public int compare(CapabilityGap o1, CapabilityGap o2) {
        int countUnlockPromptsCmp = Integer.compare(o2.unlockedPromptCount(), o1.unlockedPromptCount());
        if (countUnlockPromptsCmp != 0) {
            return countUnlockPromptsCmp;
        }

        return Integer.compare(o1.capability().ordinal(), o2.capability().ordinal());
    }
}
