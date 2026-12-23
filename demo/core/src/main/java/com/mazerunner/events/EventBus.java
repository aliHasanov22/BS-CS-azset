package com.mazerunner.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Consumer;

/**
 * Simple publish-subscribe event bus using a HashMap of event names to listeners.
 * Lets gameplay code notify HUD, screens, and audio without calling them directly.
 *
 * @author Ali Hasanov
 */
public class EventBus {

    private final HashMap<String, ArrayList<Consumer<GameEvent>>> listeners = new HashMap<>();

    /**
     * Creates an empty event bus.
     */
    public EventBus() {
    }

    /**
     * Adds a listener for an event name (such as GameEvent.KEY_COLLECTED).
     *
     * @param eventType event name to listen for
     * @param listener callback to run when that event is published
     */
    public void subscribe(String eventType, Consumer<GameEvent> listener) {
        if (!listeners.containsKey(eventType)) {
            listeners.put(eventType, new ArrayList<>());
        }
        listeners.get(eventType).add(listener);
    }

    /**
     * Removes a listener from an event name.
     *
     * @param eventType event name
     * @param listener listener to remove
     */
    public void unsubscribe(String eventType, Consumer<GameEvent> listener) {
        ArrayList<Consumer<GameEvent>> list = listeners.get(eventType);
        if (list != null) {
            list.remove(listener);
        }
    }

    /**
     * Sends an event to all listeners registered for its event name.
     *
     * @param event event to send
     */
    public void publish(GameEvent event) {
        ArrayList<Consumer<GameEvent>> list = listeners.get(event.getType());
        if (list == null) {
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            list.get(i).accept(event);
        }
    }
}
