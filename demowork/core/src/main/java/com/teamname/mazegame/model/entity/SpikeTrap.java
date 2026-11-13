package com.teamname.mazegame.model.entity;

import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.event.EventManager;
import com.teamname.mazegame.event.GameEvent;
import com.teamname.mazegame.event.GameEventType;

import java.util.HashMap;
import java.util.Map;

/**
 * Static floor trap cycling between DORMANT, ARMING, and ACTIVE lethal states.
 */
public class SpikeTrap extends Entity {
    public enum State {
        DORMANT,
        ARMING,
        ACTIVE
    }

    private State state;
    private float timer;

    public SpikeTrap(float x, float y) {
        super(x, y, AppConfig.TILE_SIZE * 0.85f, AppConfig.TILE_SIZE * 0.85f);
        this.state = State.DORMANT;
        this.timer = AppConfig.TRAP_DORMANT_TIME;
    }

    @Override
    public void update(float delta) {
        timer -= delta;
        if (timer <= 0.0f) {
            switch (state) {
                case DORMANT:
                    state = State.ARMING;
                    timer = AppConfig.TRAP_ARMING_TIME;
                    break;
                case ARMING:
                    state = State.ACTIVE;
                    timer = AppConfig.TRAP_ACTIVE_TIME;
                    Map<String, Object> data = new HashMap<>();
                    data.put("trapX", x);
                    data.put("trapY", y);
                    EventManager.getInstance().publish(new GameEvent(GameEventType.TRAP_TRIGGERED, data));
                    break;
                case ACTIVE:
                    state = State.DORMANT;
                    timer = AppConfig.TRAP_DORMANT_TIME;
                    break;
            }
        }
    }

    public boolean isLethal() {
        return state == State.ACTIVE;
    }

    public State getState() {
        return state;
    }

    public float getProgress() {
        switch (state) {
            case DORMANT: return 1.0f - (timer / AppConfig.TRAP_DORMANT_TIME);
            case ARMING: return 1.0f - (timer / AppConfig.TRAP_ARMING_TIME);
            case ACTIVE: return 1.0f - (timer / AppConfig.TRAP_ACTIVE_TIME);
            default: return 0.0f;
        }
    }
}
