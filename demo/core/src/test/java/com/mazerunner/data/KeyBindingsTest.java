package com.mazerunner.data;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.badlogic.gdx.Input;
import com.mazerunner.data.KeyBindings.Action;

/**
 * Unit tests for reading, validating, and writing KeyBindings.
 *
 * @author Maryamkhanim Babayeva
 */
class KeyBindingsTest {

    private static KeyBindings readText(String content) {
        ByteArrayInputStream stream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
        return KeyBindings.read(stream);
    }

    @Test
    void defaultsUseArrowKeysShiftAndEscape() {
        KeyBindings bindings = KeyBindings.defaults();
        assertEquals(Input.Keys.UP, bindings.keyFor(Action.UP));
        assertEquals(Input.Keys.DOWN, bindings.keyFor(Action.DOWN));
        assertEquals(Input.Keys.LEFT, bindings.keyFor(Action.LEFT));
        assertEquals(Input.Keys.RIGHT, bindings.keyFor(Action.RIGHT));
        assertEquals(Input.Keys.SHIFT_LEFT, bindings.keyFor(Action.SPRINT));
        assertEquals(Input.Keys.ESCAPE, bindings.keyFor(Action.PAUSE));
    }

    @Test
    void loadsCustomKeysIncludingLettersAndSpace() {
        KeyBindings bindings = readText("up = W\nleft = A\nsprint = SPACE\npause = P");
        assertEquals(Input.Keys.W, bindings.keyFor(Action.UP));
        assertEquals(Input.Keys.A, bindings.keyFor(Action.LEFT));
        assertEquals(Input.Keys.SPACE, bindings.keyFor(Action.SPRINT));
        assertEquals(Input.Keys.P, bindings.keyFor(Action.PAUSE));
    }

    @Test
    void invalidKeyFallsBackToDefault() {
        KeyBindings bindings = readText("up = NOT_A_REAL_KEY\ndown = S");
        assertEquals(Input.Keys.UP, bindings.keyFor(Action.UP));
        assertEquals(Input.Keys.S, bindings.keyFor(Action.DOWN));
    }

    @Test
    void writeAndReadPreservesBindings() throws IOException {
        KeyBindings original = readText("up = W\ndown = S\nleft = A\nright = D\nsprint = SHIFT_RIGHT");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        original.write(out);

        KeyBindings loaded = KeyBindings.read(new ByteArrayInputStream(out.toByteArray()));
        assertEquals(Input.Keys.W, loaded.keyFor(Action.UP));
        assertEquals(Input.Keys.D, loaded.keyFor(Action.RIGHT));
        assertEquals(Input.Keys.SHIFT_RIGHT, loaded.keyFor(Action.SPRINT));
    }
}
