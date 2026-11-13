package com.teamname.mazegame.event;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Central publish-subscribe event notification bus.
 */
public final class EventManager {
    private static final EventManager INSTANCE = new EventManager();

    private final Map<GameEventType, List<GameEventListener>> listeners = new EnumMap<>(GameEventType.class);

    private EventManager() {
        for (GameEventType type : GameEventType.values()) {
            listeners.put(type, new ArrayList<>());
        }
    }

    public static EventManager getInstance() {
        return INSTANCE;
    }

    public void subscribe(GameEventType type, GameEventListener listener) {
        if (type != null && listener != null) {
            listeners.get(type).add(listener);
        }
    }

    public void unsubscribe(GameEventType type, GameEventListener listener) {
        if (type != null && listener != null) {
            listeners.get(type).remove(listener);
        }
    }

    public void clearAllListeners() {
        for (List<GameEventListener> list : listeners.values()) {
            list.clear();
        }
    }

    public void publish(GameEvent event) {
        if (event == null) return;
        List<GameEventListener> targetList = listeners.get(event.getType());
        if (targetList != null && !targetList.isEmpty()) {
            // Iterate over copy to prevent concurrent modification if listener modifies subscriptions
            List<GameEventListener> copy = new ArrayList<>(targetList);
            for (GameEventListener listener : copy) {
                listener.onGameEvent(event);
            }
        }
    }
}
