package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.comparators.CapabilityGapComparator;
import bg.sofia.uni.fmi.mjt.vibe.comparators.ModelScoreComparator;
import bg.sofia.uni.fmi.mjt.vibe.comparators.MostCommonCapabilityComparator;
import bg.sofia.uni.fmi.mjt.vibe.comparators.PromptModelScoreComparator;
import bg.sofia.uni.fmi.mjt.vibe.entity.BatchAssignment;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.PromptModelScore;
import bg.sofia.uni.fmi.mjt.vibe.entity.RoutingResult;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.NoEligibleModelException;
import bg.sofia.uni.fmi.mjt.vibe.scoring.ScoringStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VibeOrchestrator implements VibeOrchestratorAPI {
    private final Map<String, Model> models;

    public VibeOrchestrator() {
        this.models = new HashMap<>();
    }

    @Override
    public Model registerModel(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        if (models.containsKey(model.id())) {
            throw new ModelAlreadyExistsException("Model with id = " + model.id() + " already exists");
        }

        models.put(model.id(), model);

        return model;
    }

    @Override
    public Model deregisterModel(String modelId) {
        if (modelId == null || modelId.isBlank()) {
            throw new IllegalArgumentException("Model cannot be null or blank");
        }

        if (!models.containsKey(modelId)) {
            throw new ModelNotFoundException("Model with id = " + modelId + " doesn't exist");
        }

        return models.remove(modelId);
    }

    @Override
    public RoutingResult route(Prompt prompt, ScoringStrategy strategy) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        List<Model> possibleModels = findEligibleModels(prompt);

        if (possibleModels.isEmpty()) {
            throw new NoEligibleModelException("There aren't models for prompt with id" + prompt.id());
        }

        List<Map.Entry<String, Double>> sortedModels = calculateScoringResultSorted(prompt, strategy, possibleModels);
        return createRoutingResult(prompt, sortedModels);
    }

    @Override
    public List<Model> findEligibleModels(Prompt prompt) {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        List<Model> acceptedModels = new ArrayList<>();

        for (Model model : models.values()) {
            if (isEligible(model, prompt)) {
                acceptedModels.add(model);
            }
        }

        acceptedModels.sort(new Comparator<Model>() {
            @Override
            public int compare(Model m1, Model m2) {
                return m1.id().compareTo(m2.id());
            }
        });

        return Collections.unmodifiableList(acceptedModels);
    }

    @Override
    public BatchAssignment routeBatch(List<Prompt> prompts, ScoringStrategy strategy) {
        if (prompts == null) {
            throw new IllegalArgumentException("Prompts cannot be null");
        }

        for (Prompt prompt : prompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Prompts cannot contain a null prompt");
            }
        }

        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        List<PromptModelScore> pairs = generateAllPossiblePairs(prompts, strategy);

        Set<String> assignedPromptIds = new HashSet<>();
        Map<String, Integer> remainingCapacity = new HashMap<>();
        Map<String, String> promptToModel = new HashMap<>();
        for (Model model : models.values()) {
            remainingCapacity.put(model.id(), model.capacity());
        }

        double totalScore = assignPairs(pairs, remainingCapacity, promptToModel, assignedPromptIds);

        return createBatchAssignment(promptToModel, prompts, assignedPromptIds, totalScore);
    }

    @Override
    public BatchAssignment routeBatchOptimal(List<Prompt> prompts, ScoringStrategy strategy) {
        if (prompts == null) {
            throw new IllegalArgumentException("Prompts cannot be null");
        }

        for (Prompt prompt : prompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Prompts cannot contain a null prompt");
            }
        }

        if (strategy == null) {
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        List<PromptModelScore> pairs = generateAllPossiblePairs(prompts, strategy);
        Map<String, Integer> remainingCapacity = new HashMap<>();

        for (Model model : models.values()) {
            remainingCapacity.put(model.id(), model.capacity());
        }

        Map<String, String> promptToModel = new HashMap<>();
        Set<String> assignedPromptIds = new HashSet<>();

        OptimalAssignment best = new OptimalAssignment();
        findOptimalAssignment(0, pairs, remainingCapacity, promptToModel, assignedPromptIds, 0.0, best);
        return createBatchAssignment(best.promptToModel, prompts, best.assignedPromptIds, best.totalScore);
    }

    @Override
    public List<CapabilityGap> analyzeCapabilityGaps(List<Prompt> prompts, int limit) {
        if (prompts == null) {
            throw new IllegalArgumentException("Prompts cannot be null");
        }

        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }

        for (Prompt prompt : prompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Prompts cannot contain null elements");
            }
        }

        Set<Capability> fleetCapabilities = allCapabilities();
        Map<Capability, Integer> unlockCounts = new HashMap<>();

        for (Prompt prompt : prompts) {
            countUnlockableCapability(prompt, fleetCapabilities, unlockCounts);
        }
        List<CapabilityGap> result = new ArrayList<>();
        for (Map.Entry<Capability, Integer> entry : unlockCounts.entrySet()) {
            result.add(new CapabilityGap(entry.getKey(), entry.getValue()));
        }

        result.sort(new CapabilityGapComparator());
        int resultSize = Math.min(limit, result.size());
        return List.copyOf(result.subList(0, resultSize));
    }

    @Override
    public FleetStatistics getFleetStatistics(List<Prompt> observedPrompts) {
        if (observedPrompts == null) {
            throw new IllegalArgumentException("Observed prompts cannot be null");
        }

        for (Prompt prompt : observedPrompts) {
            if (prompt == null) {
                throw new IllegalArgumentException("Observed prompts cannot cantain null prompts");
            }
        }

        Capability mostCommon = mostCommonCapability();
        Capability mostDemanded = mostDemandedCapability(observedPrompts);
        String cheapestModelId = cheapestModelId();
        double averageContext = averageContextWindow();

        return new FleetStatistics(models.size(), mostCommon, mostDemanded, cheapestModelId, averageContext);

    }

    private Capability mostCommonCapability() {
        if (models.isEmpty()) {
            return null;
        }

        Map<Capability, Integer> countCapability = new HashMap<>();

        for (Model model : models.values()) {
            for (Capability capability : model.capabilities()) {
                countCapability.put(capability, countCapability.getOrDefault(capability, 0) + 1);
            }
        }

        List<Map.Entry<Capability, Integer>> result = new ArrayList<>();
        for (var entry : countCapability.entrySet()) {
            result.add(Map.entry(entry.getKey(), entry.getValue()));
        }

        result.sort(new MostCommonCapabilityComparator());
        return result.get(0).getKey();
    }

    private Capability mostDemandedCapability(List<Prompt> observedPrompts) {
        if (observedPrompts.isEmpty()) {
            return null;
        }
        Map<Capability, Integer> countCapability = new HashMap<>();

        for (Prompt prompt : observedPrompts) {
            for (Capability capability : prompt.requiredCapabilities()) {
                countCapability.put(capability, countCapability.getOrDefault(capability, 0) + 1);
            }
        }

        List<Map.Entry<Capability, Integer>> result = new ArrayList<>(countCapability.entrySet());
        result.sort(new MostCommonCapabilityComparator());

        return result.get(0).getKey();
    }

    private String cheapestModelId() {
        Model cheapest = null;

        for (Model model : models.values()) {
            if (cheapest == null || model.costPerKToken().compareTo(cheapest.costPerKToken()) < 0
                || (model.costPerKToken().compareTo(cheapest.costPerKToken()) == 0
                && model.id().compareTo(cheapest.id()) < 0)) {
                cheapest = model;
            }
        }

        return cheapest == null ? null : cheapest.id();
    }

    private double averageContextWindow() {
        if (models.isEmpty()) {
            return 0.0;
        }

        double sum = 0;
        for (Model model : models.values()) {
            sum += model.contextWindowTokens();
        }
        double size = models.size();
        return sum / size;
    }

    private boolean isEligible(Model model, Prompt prompt) {
        for (Capability capability : prompt.requiredCapabilities()) {
            if (!model.capabilities().contains(capability)) {
                return false;
            }
        }

        return isEligibleExceptCapabilities(model, prompt);
    }

    private boolean isEligibleExceptCapabilities(Model model, Prompt prompt) {

        if (model.contextWindowTokens() < prompt.estimatedTokens()) {
            return false;
        }

        if (model.costPerKToken().compareTo(prompt.maxCostPerKToken()) > 0) {
            return false;
        }

        if (model.latencyMillis() > prompt.maxLatencyMillis()) {
            return false;
        }
        return true;
    }

    private Set<Capability> allCapabilities() {
        Set<Capability> capabilities = new HashSet<>();

        for (Model model : models.values()) {
            capabilities.addAll(model.capabilities());
        }

        return capabilities;
    }

    private Capability findSingleMissingCapability(Prompt prompt, Set<Capability> fleetCapabilities) {
        Capability missing = null;

        for (Capability capability : prompt.requiredCapabilities()) {

            if (!fleetCapabilities.contains(capability)) {
                if (missing != null) {
                    return null;
                }

                missing = capability;
            }
        }

        return missing;
    }

    private boolean canUnlockPrompt(Prompt prompt, Capability missing) {
        for (Model model : models.values()) {
            if (!isEligibleExceptCapabilities(model, prompt)) {
                continue;
            }
            boolean supportsOtherCapabilities = true;

            for (Capability capability : prompt.requiredCapabilities()) {
                if (capability != missing && !model.capabilities().contains(capability)) {
                    supportsOtherCapabilities = false;
                    break;
                }
            }

            if (supportsOtherCapabilities) {
                return true;
            }
        }

        return false;
    }

    private void countUnlockableCapability(Prompt prompt, Set<Capability> fleetCapabilities,
                                           Map<Capability, Integer> unlockCounts) {
        if (hasEligibleModel(prompt)) {
            return;
        }

        Capability missing = findSingleMissingCapability(prompt, fleetCapabilities);

        if (missing == null || !canUnlockPrompt(prompt, missing)) {
            return;
        }

        unlockCounts.put(missing, unlockCounts.getOrDefault(missing, 0) + 1);
    }

    private boolean hasEligibleModel(Prompt prompt) {
        for (Model model : models.values()) {
            if (isEligible(model, prompt)) {
                return true;
            }
        }

        return false;
    }

    private RoutingResult createRoutingResult(Prompt prompt, List<Map.Entry<String, Double>> sortedModels) {
        Model chosen = models.get(sortedModels.getFirst().getKey());
        double scoreChosen = sortedModels.getFirst().getValue();
        List<Model> alternatives = new ArrayList<>();

        for (int i = 1; i < sortedModels.size(); i++) {
            alternatives.add(models.get(sortedModels.get(i).getKey()));
        }

        return new RoutingResult(prompt, chosen, scoreChosen, alternatives);
    }

    private List<Map.Entry<String, Double>> calculateScoringResultSorted(Prompt prompt,
                                                                         ScoringStrategy strategy,
                                                                         List<Model> possibleModels) {

        Map<String, Double> modelIdScore = new HashMap<>();

        for (Model model : possibleModels) {
            double score = strategy.score(model, prompt);
            modelIdScore.put(model.id(), score);
        }

        List<Map.Entry<String, Double>> sortedModels = new ArrayList<>(modelIdScore.entrySet());
        Collections.sort(sortedModels, new ModelScoreComparator());

        return sortedModels;
    }

    private List<PromptModelScore> generateAllPossiblePairs(List<Prompt> prompts, ScoringStrategy strategy) {
        List<PromptModelScore> pairs = new ArrayList<>();

        for (Prompt prompt : prompts) {
            for (Model model : models.values()) {
                if (isEligible(model, prompt)) {
                    double score = strategy.score(model, prompt);
                    pairs.add(new PromptModelScore(prompt, model, score));
                }
            }
        }

        pairs.sort(new PromptModelScoreComparator());

        return pairs;
    }

    private BatchAssignment createBatchAssignment(Map<String, String> promptToModel, List<Prompt> prompts,
                                                  Set<String> assignedPromptIds, double totalScore) {

        List<String> unassignedpromptIds = new ArrayList<>();
        for (Prompt prompt : prompts) {
            if (!assignedPromptIds.contains(prompt.id())) {
                unassignedpromptIds.add(prompt.id());
            }
        }

        return new BatchAssignment(promptToModel, unassignedpromptIds, totalScore);
    }

    private double assignPairs(List<PromptModelScore> pairs, Map<String, Integer> remainingCapacity,
                               Map<String, String> promptToModel, Set<String> assignedPromptIds) {

        double totalScore = 0.0;

        for (PromptModelScore pair : pairs) {
            String promptId = pair.prompt().id();
            String modelId = pair.model().id();

            int capacity = remainingCapacity.get(modelId);

            if (!assignedPromptIds.contains(promptId) && capacity > 0) {
                assignedPromptIds.add(promptId);
                promptToModel.put(promptId, modelId);

                remainingCapacity.put(modelId, capacity - 1);

                totalScore += pair.score();
            }
        }

        return totalScore;
    }

    private void findOptimalAssignment(int index, List<PromptModelScore> pairs, Map<String, Integer> remainingCapacity,
                                       Map<String, String> promptToModel, Set<String> assignedPromptIds,
                                       double currentScore, OptimalAssignment best) {
        if (index == pairs.size()) {

            if (Double.compare(currentScore, best.totalScore) > 0) {
                best.totalScore = currentScore;
                best.promptToModel = new HashMap<>(promptToModel);
                best.assignedPromptIds = new HashSet<>(assignedPromptIds);
            }
            return;
        }
        PromptModelScore pair = pairs.get(index);
        String promptId = pair.prompt().id();
        String modelId = pair.model().id();
        int capacity = remainingCapacity.get(modelId);
        if (!assignedPromptIds.contains(promptId) && capacity > 0) {
            assignedPromptIds.add(promptId);
            promptToModel.put(promptId, modelId);
            remainingCapacity.put(modelId, capacity - 1);

            findOptimalAssignment(index + 1, pairs, remainingCapacity, promptToModel,
                assignedPromptIds, currentScore + pair.score(), best);

            assignedPromptIds.remove(promptId);
            promptToModel.remove(promptId);
            remainingCapacity.put(modelId, capacity);
        }

        findOptimalAssignment(index + 1, pairs, remainingCapacity,
            promptToModel, assignedPromptIds, currentScore, best);
    }

    private static class OptimalAssignment {
        private double totalScore = Double.NEGATIVE_INFINITY;

        private Map<String, String> promptToModel = new HashMap<>();

        private Set<String> assignedPromptIds = new HashSet<>();
    }
}