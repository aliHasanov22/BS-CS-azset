package com.mazerunner.data;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import com.badlogic.gdx.Input;

/**
 * Stores keyboard bindings and reads or writes them as a .properties file.
 *
 * @author Maryamkhanim Babayeva
 */
public final class KeyBindings {

    /**
     * Actions that can be bound to a key.
     */
    public enum Action {
        /** Move up. */
        UP,
        /** Move down. */
        DOWN,
        /** Move left. */
        LEFT,
        /** Move right. */
        RIGHT,
        /** Hold to sprint. */
        SPRINT,
        /** Pause game. */
        PAUSE
    }

    private final Map<Action, Integer> bindings = new HashMap<>();

    private KeyBindings() {
        bindings.put(Action.UP, Input.Keys.UP);
        bindings.put(Action.DOWN, Input.Keys.DOWN);
        bindings.put(Action.LEFT, Input.Keys.LEFT);
        bindings.put(Action.RIGHT, Input.Keys.RIGHT);
        bindings.put(Action.SPRINT, Input.Keys.SHIFT_LEFT);
        bindings.put(Action.PAUSE, Input.Keys.ESCAPE);
    }

    /**
     * Returns a new KeyBindings set to the default keys.
     *
     * @return default bindings
     */
    public static KeyBindings defaults() {
        return new KeyBindings();
    }

    /**
     * Returns the libGDX key code for an action.
     *
     * @param action player action
     * @return key code
     */
    public int keyFor(Action action) {
        return bindings.get(action);
    }

    /**
     * Reads custom key bindings from a properties stream.
     * Invalid or missing keys keep their default values.
     *
     * @param in input stream
     * @return loaded KeyBindings
     */
    public static KeyBindings read(InputStream in) {
        KeyBindings result = defaults();
        if (in == null) {
            return result;
        }
        Properties props = new Properties();
        try {
            props.load(in);
        } catch (IOException e) {
            return result;
        }
        for (Action action : Action.values()) {
            String value = props.getProperty(action.name().toLowerCase());
            if (value == null) {
                continue;
            }
            int code = findKeyCode(value.trim().toUpperCase());
            if (code != -1) {
                result.bindings.put(action, code);
            }
        }
        return result;
    }

    /**
     * Saves the current bindings into an output stream.
     *
     * @param out output stream
     * @throws IOException if writing fails
     */
    public void write(OutputStream out) throws IOException {
        Properties props = new Properties();
        for (Action action : Action.values()) {
            props.setProperty(action.name().toLowerCase(), findKeyName(bindings.get(action)));
        }
        props.store(out, "Key Bindings");
    }

    private static int findKeyCode(String name) {
        if ("SHIFT_LEFT".equals(name)) return Input.Keys.SHIFT_LEFT;
        if ("SHIFT_RIGHT".equals(name)) return Input.Keys.SHIFT_RIGHT;
        if ("ESCAPE".equals(name)) return Input.Keys.ESCAPE;
        if ("SPACE".equals(name)) return Input.Keys.SPACE;
        return Input.Keys.valueOf(name);
    }

    private static String findKeyName(int code) {
        if (code == Input.Keys.SHIFT_LEFT) return "SHIFT_LEFT";
        if (code == Input.Keys.SHIFT_RIGHT) return "SHIFT_RIGHT";
        if (code == Input.Keys.ESCAPE) return "ESCAPE";
        if (code == Input.Keys.SPACE) return "SPACE";
        return Input.Keys.toString(code).toUpperCase();
    }
}
