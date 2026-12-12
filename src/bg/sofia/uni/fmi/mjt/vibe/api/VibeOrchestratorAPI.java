package bg.sofia.uni.fmi.mjt.vibe.api;

import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.List;

public interface VibeOrchestratorAPI {

    public Model registerModel(Model model);

    public Model deregisterModel(String modelId);

    public RoutingResult route(Prompt prompt, ScoringStrategy strategy);

    public List<Model> findEligibleModels(Prompt prompt);

    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy);

    public BatchAssignment routeBatchOptimal(List<Prompt> prompts, ScoringStrategy strategy);

    public List<CapabilityGap> analyzeCapabilityGaps(List<Prompt> prompts, int limit);

    public FleetStatistics getFleetStatistics(List<Prompt> observedPrompts);
}