package com.teamname.mazegame.event;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Immutable event notification dispatched through EventManager.
 */
public final class GameEvent {
    private final GameEventType type;
    private final Map<String, Object> data;

    public GameEvent(GameEventType type) {
        this(type, Collections.emptyMap());
    }

    public GameEvent(GameEventType type, Map<String, Object> data) {
        this.type = type;
        this.data = Collections.unmodifiableMap(new HashMap<>(data));
    }

    public GameEventType getType() {
        return type;
    }

    public Object get(String key) {
        return data.get(key);
    }

    public int getInt(String key, int defaultValue) {
        Object val = data.get(key);
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        return defaultValue;
    }

    public float getFloat(String key, float defaultValue) {
        Object val = data.get(key);
        if (val instanceof Number) {
            return ((Number) val).floatValue();
        }
        return defaultValue;
    }

    public String getString(String key, String defaultValue) {
        Object val = data.get(key);
        return val != null ? val.toString() : defaultValue;
    }
}
