package bg.sofia.uni.fmi.mjt.vibe;

import bg.sofia.uni.fmi.mjt.vibe.api.VibeOrchestratorAPI;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelAlreadyExistsException;
import bg.sofia.uni.fmi.mjt.vibe.exceptions.ModelNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelRegistryTest {

    private VibeOrchestratorAPI vibeOrchestrator;
    private Model model;

    @BeforeEach
    void setUp() {
        vibeOrchestrator = new VibeOrchestrator();
        model = new Model("model-1", Set.of(Capability.CODING), BigDecimal.ONE, 1000,500,0.8,2);
    }

    @Test
    void registerModel_whenModelIsValid_registersAndReturnsModel() {
        Model registered = vibeOrchestrator.registerModel(model);

        assertNotNull(registered, "Registered model should not be null");
        assertEquals(model, registered, "Returned model should match input model");
    }

    @Test
    void registerModel_whenModelIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> vibeOrchestrator.registerModel(null),
            "Registering null model should throw IllegalArgumentException");
    }

    @Test
    void registerModel_whenModelIdAlreadyExists_throwsModelAlreadyExistsException() {
        vibeOrchestrator.registerModel(model);

        assertThrows(ModelAlreadyExistsException.class, () -> vibeOrchestrator.registerModel(model),
            "Registering duplicate model id should throw ModelAlreadyExistsException");
    }

    @Test
    void deregisterModel_whenModelExists_removesAndReturnsModel() {
        vibeOrchestrator.registerModel(model);

        Model removed = vibeOrchestrator.deregisterModel("model-1");

        assertEquals(model, removed, "Deregistered model should match registered model");
        assertThrows(ModelNotFoundException.class, () -> vibeOrchestrator.deregisterModel("model-1"),
            "Deregistering already removed model should throw ModelNotFoundException");
    }

    @Test
    void deregisterModel_whenModelIdIsNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> vibeOrchestrator.deregisterModel(null),
            "Deregistering with null id should throw IllegalArgumentException");
    }

    @Test
    void deregisterModel_whenModelIdIsBlank_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> vibeOrchestrator.deregisterModel("   "),
            "Deregistering with blank id should throw IllegalArgumentException"
        );
    }

    @Test
    void deregisterModel_whenModelDoesNotExist_throwsModelNotFoundException() {
        assertThrows(ModelNotFoundException.class, () -> vibeOrchestrator.deregisterModel("missing-id"),
            "Deregistering unknown model id should throw ModelNotFoundException"
        );
    }
}