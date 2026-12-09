package com.mazerunner.data;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.mazerunner.core.GameWorld;

/**
 * Unit tests for MapValidator border and BFS reachability checks.
 *
 * @author Maryamkhanim Babayeva
 */
class MapValidatorTest {

    private static GameWorld parseRows(String... rowsTopToBottom) {
        List<String> lines = new ArrayList<>();
        int height = rowsTopToBottom.length;
        for (int y = 0; y < height; y++) {
            String row = rowsTopToBottom[height - 1 - y];
            for (int x = 0; x < row.length(); x++) {
                lines.add(x + "," + y + " = " + row.charAt(x));
            }
        }
        String text = String.join("\n", lines);
        return new MapLoader().read(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void acceptsValidMazeWithBorderEntry() {
        GameWorld world = parseRows(
                "1111111",
                "2006401",
                "1111101",
                "1111103",
                "1111111"
        );
        assertDoesNotThrow(() -> MapValidator.validate(world));
    }

    @Test
    void acceptsValidMazeWithInteriorEntry() {
        GameWorld world = parseRows(
                "1111111",
                "1206001",
                "1111101",
                "1111103",
                "1111111"
        );
        assertDoesNotThrow(() -> MapValidator.validate(world));
    }

    @Test
    void rejectsExitInsideMazeNotOnBorder() {
        GameWorld world = parseRows(
                "1111111",
                "2006001",
                "1111101",
                "1111131",
                "1111111"
        );
        assertThrows(BadFormatException.class, () -> MapValidator.validate(world));
    }

    @Test
    void rejectsBlockedExit() {
        GameWorld world = parseRows(
                "1111111",
                "2006001",
                "1111111",
                "1111103",
                "1111111"
        );
        assertThrows(BadFormatException.class, () -> MapValidator.validate(world));
    }

    @Test
    void rejectsWalledOffKey() {
        GameWorld world = parseRows(
                "1111111",
                "2000001",
                "1111101",
                "1611103",
                "1111111"
        );
        assertThrows(BadFormatException.class, () -> MapValidator.validate(world));
    }

    @Test
    void rejectsKeyReachableOnlyThroughLockedExit() {
        GameWorld world = parseRows(
                "1113111",
                "1600111",
                "1111111",
                "2000003",
                "1111111"
        );
        assertThrows(BadFormatException.class, () -> MapValidator.validate(world));
    }
}
