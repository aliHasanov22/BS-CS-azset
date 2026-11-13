package com.teamname.mazegame.model.entity;

import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.event.EventManager;
import com.teamname.mazegame.event.GameEvent;
import com.teamname.mazegame.event.GameEventType;

import java.util.HashMap;
import java.util.Map;

/**
 * Invented unique obstacle: Chrono-Resonance Barrier.
 * Alternates between:
 * 1. PERMEABLE (harmless, passable)
 * 2. WARNING (pulsing visual/audio warning, passable but dangerous)
 * 3. LETHAL (impassable solid energy wall; damages and knocks back)
 */
public class ChronoBarrier extends Entity {
    public enum Phase {
        PERMEABLE,
        WARNING,
        LETHAL
    }

    private Phase phase;
    private float timer;

    public ChronoBarrier(float x, float y) {
        super(x, y, AppConfig.TILE_SIZE * 0.95f, AppConfig.TILE_SIZE * 0.95f);
        this.phase = Phase.PERMEABLE;
        this.timer = AppConfig.BARRIER_PERMEABLE_TIME;
    }

    @Override
    public void update(float delta) {
        timer -= delta;
        if (timer <= 0.0f) {
            switch (phase) {
                case PERMEABLE:
                    phase = Phase.WARNING;
                    timer = AppConfig.BARRIER_WARNING_TIME;
                    break;
                case WARNING:
                    phase = Phase.LETHAL;
                    timer = AppConfig.BARRIER_LETHAL_TIME;
                    break;
                case LETHAL:
                    phase = Phase.PERMEABLE;
                    timer = AppConfig.BARRIER_PERMEABLE_TIME;
                    break;
            }
            Map<String, Object> data = new HashMap<>();
            data.put("barrierX", x);
            data.put("barrierY", y);
            data.put("newPhase", phase.name());
            EventManager.getInstance().publish(new GameEvent(GameEventType.BARRIER_PHASE_CHANGED, data));
        }
    }

    public boolean isSolid() {
        return phase == Phase.LETHAL;
    }

    public boolean isDamaging() {
        return phase == Phase.LETHAL;
    }

    public Phase getPhase() {
        return phase;
    }

    public float getProgress() {
        switch (phase) {
            case PERMEABLE: return 1.0f - (timer / AppConfig.BARRIER_PERMEABLE_TIME);
            case WARNING: return 1.0f - (timer / AppConfig.BARRIER_WARNING_TIME);
            case LETHAL: return 1.0f - (timer / AppConfig.BARRIER_LETHAL_TIME);
            default: return 0.0f;
        }
    }
}
