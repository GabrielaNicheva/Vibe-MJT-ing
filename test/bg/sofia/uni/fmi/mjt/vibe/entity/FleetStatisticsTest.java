package bg.sofia.uni.fmi.mjt.vibe.entity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FleetStatisticsTest {

    @Test
    void constructor_whenTotalModelsIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new FleetStatistics(-1, Capability.CODING,
                Capability.REASONING, "model1", 100),
            "Constructor should throw IllegalArgumentException when total models is negative");
    }

    @Test
    void constructor_whenAverageContextWindowIsNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new FleetStatistics(2, Capability.CODING,
                Capability.REASONING, "model1", -1),
            "Constructor should throw IllegalArgumentException when average context window is negative");
    }

    @Test
    void constructor_whenCheapestModelIdIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new FleetStatistics(2, Capability.CODING,
                Capability.REASONING, "   ", 100),
            "Constructor should throw IllegalArgumentException when cheapest model id is blank");
    }

    @Test
    void constructor_whenArgumentsAreValid_createsFleetStatistics() {
        FleetStatistics result = new FleetStatistics(3, Capability.CODING, Capability.REASONING, "model1", 4096);

        assertEquals(3, result.totalModels(),"Fleet statistics should contain the provided total model count");
        assertEquals(Capability.CODING, result.mostCommonCapability(),"Fleet statistics should contain the most common capability");
        assertEquals(Capability.REASONING, result.mostDemandedCapability(),"Fleet statistics should contain the most demanded capability");
        assertEquals("model1", result.cheapestModelId(),"Fleet statistics should contain the cheapest model id");
        assertEquals(4096, result.averageContextWindow(),"Fleet statistics should contain the provided average context window");
    }

    @Test
    void constructor_whenTotalModelsIsZero_createsFleetStatistics() {
        FleetStatistics result = new FleetStatistics(0, null, null, null, 0);

        assertEquals(0, result.totalModels(),"Constructor should accept a total model count equal to zero");
    }

    @Test
    void constructor_whenCheapestModelIdIsNull_createsFleetStatistics() {
        FleetStatistics result = new FleetStatistics(0, null, null, null, 0);

        assertNull(result.cheapestModelId(),"Cheapest model id should be null when no cheapest model is provided");
    }

    @Test
    void constructor_whenCapabilitiesAreNull_createsFleetStatistics() {
        FleetStatistics result = new FleetStatistics(0, null, null, null, 0);

        assertNull(result.mostCommonCapability(),"Most common capability should be null when no capability is provided");
        assertNull(result.mostDemandedCapability(),"Most demanded capability should be null when no capability is provided");
    }

}
