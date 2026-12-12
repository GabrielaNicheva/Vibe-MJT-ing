package bg.sofia.uni.fmi.mjt.vibe.comparators;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;

import java.util.Comparator;
import java.util.Map;

public class MostCommonCapabilityComparator implements Comparator<Map.Entry<Capability, Integer>> {
    @Override
    public int compare(Map.Entry<Capability, Integer> o1, Map.Entry<Capability, Integer> o2) {
        int cmp = Integer.compare(o2.getValue(), o1.getValue());
        if (cmp != 0) {
            return cmp;
        }
        return Integer.compare(o1.getKey().ordinal(), o2.getKey().ordinal());
    }
}
