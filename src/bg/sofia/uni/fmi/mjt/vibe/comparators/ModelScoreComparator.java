package bg.sofia.uni.fmi.mjt.vibe.comparators;

import java.util.Comparator;
import java.util.Map;

public class ModelScoreComparator implements Comparator<Map.Entry<String, Double>> {
    @Override
    public int compare(Map.Entry<String, Double> o1, Map.Entry<String, Double> o2) {
        int scoreComparison = Double.compare(o2.getValue(), o1.getValue());
        if (scoreComparison != 0) {
            return scoreComparison;
        }
        return o1.getKey().compareTo(o2.getKey());
    }
}
