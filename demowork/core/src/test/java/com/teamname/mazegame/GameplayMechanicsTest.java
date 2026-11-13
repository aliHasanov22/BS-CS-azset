package com.teamname.mazegame;

import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.model.entity.ChronoBarrier;
import com.teamname.mazegame.model.entity.Player;
import com.teamname.mazegame.model.entity.SpikeTrap;
import com.teamname.mazegame.model.world.GameState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameplayMechanicsTest {

    @Test
    public void testPlayerInvulnerabilityDebounce() {
        Player player = new Player(100, 100);
        assertFalse(player.isInvulnerable(), "Player should start vulnerable.");

        player.triggerInvulnerability(AppConfig.DAMAGE_DEBOUNCE_TIME);
        assertTrue(player.isInvulnerable(), "Player should enter invulnerability window.");

        // Simulate 0.5s passing
        player.update(0.5f);
        assertTrue(player.isInvulnerable(), "Player should still be invulnerable at 0.5s.");

        // Simulate another 0.8s passing (total 1.3s > 1.2s)
        player.update(0.8f);
        assertFalse(player.isInvulnerable(), "Player should return to vulnerable after debounce duration.");
    }

    @Test
    public void testGameStateLivesAndGameOver() {
        GameState state = new GameState();
        assertEquals(3, state.getLives());
        assertFalse(state.isGameOver());

        state.takeDamage(1);
        assertEquals(2, state.getLives());
        assertFalse(state.isGameOver());

        state.takeDamage(1);
        assertEquals(1, state.getLives());
        assertFalse(state.isGameOver());

        state.takeDamage(1);
        assertEquals(0, state.getLives());
        assertTrue(state.isGameOver(), "Reaching 0 lives must trigger game over state.");
    }

    @Test
    public void testKeyCollectionAndScoreCalculation() {
        GameState state = new GameState();
        assertFalse(state.hasKey());
        assertEquals(0, state.getScore());

        state.collectKey();
        assertTrue(state.hasKey());
        assertEquals(500, state.getScore(), "Collecting key must award 500 points.");

        // Collecting again should be idempotent
        state.collectKey();
        assertEquals(500, state.getScore());
    }

    @Test
    public void testSpikeTrapStateCycling() {
        SpikeTrap trap = new SpikeTrap(50, 50);
        assertEquals(SpikeTrap.State.DORMANT, trap.getState());
        assertFalse(trap.isLethal(), "Dormant spike trap must not be lethal.");

        // Advance past dormant duration (2.0s)
        trap.update(2.1f);
        assertEquals(SpikeTrap.State.ARMING, trap.getState());
        assertFalse(trap.isLethal(), "Arming trap is warning only; not lethal yet.");

        // Advance past arming duration (0.6s)
        trap.update(0.7f);
        assertEquals(SpikeTrap.State.ACTIVE, trap.getState());
        assertTrue(trap.isLethal(), "Active spike trap MUST be lethal.");

        // Advance past active duration (1.4s)
        trap.update(1.5f);
        assertEquals(SpikeTrap.State.DORMANT, trap.getState(), "Trap must cycle back to DORMANT.");
        assertFalse(trap.isLethal());
    }

    @Test
    public void testChronoBarrierPhaseCycling() {
        ChronoBarrier barrier = new ChronoBarrier(60, 60);
        assertEquals(ChronoBarrier.Phase.PERMEABLE, barrier.getPhase());
        assertFalse(barrier.isSolid(), "Phase 1: Permeable is passable.");
        assertFalse(barrier.isDamaging(), "Phase 1: Permeable is harmless.");

        // Advance past permeable duration (2.0s)
        barrier.update(2.1f);
        assertEquals(ChronoBarrier.Phase.WARNING, barrier.getPhase());
        assertFalse(barrier.isSolid());

        // Advance past warning duration (0.8s)
        barrier.update(0.9f);
        assertEquals(ChronoBarrier.Phase.LETHAL, barrier.getPhase());
        assertTrue(barrier.isSolid(), "Phase 3: Lethal barrier acts as solid blocking wall.");
        assertTrue(barrier.isDamaging(), "Phase 3: Lethal barrier deals contact damage.");

        // Advance past lethal duration (1.5s)
        barrier.update(1.6f);
        assertEquals(ChronoBarrier.Phase.PERMEABLE, barrier.getPhase(), "Must cycle back to PERMEABLE.");
    }
}
