package com.mazerunner.data;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.mazerunner.core.GameWorld;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.Key;
import com.mazerunner.entities.Trap;
import com.mazerunner.entities.Wall;

/**
 * Unit tests for reading .properties map files with MapLoader.
 *
 * @author Maryamkhanim Babayeva
 */
class MapLoaderTest {

    private static List<String> validMapLines() {
        List<String> lines = new ArrayList<>();
        lines.add("0,0 = 1");
        lines.add("1,0 = 1");
        lines.add("2,0 = 1");
        lines.add("3,0 = 1");
        lines.add("4,0 = 1");
        lines.add("0,1 = 2");
        lines.add("1,1 = 6");
        lines.add("2,1 = 4");
        lines.add("3,1 = 0");
        lines.add("4,1 = 3");
        lines.add("0,2 = 1");
        lines.add("1,2 = 1");
        lines.add("2,2 = 1");
        lines.add("3,2 = 1");
        lines.add("4,2 = 1");
        return lines;
    }

    private static GameWorld parse(List<String> lines) {
        String text = String.join("\n", lines);
        ByteArrayInputStream stream = new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
        return new MapLoader().read(stream);
    }

    @Test
    void readsValidMapIntoGameWorld() {
        GameWorld world = parse(validMapLines());

        assertEquals(5, world.getMap().getWidth());
        assertEquals(3, world.getMap().getHeight());
        assertTrue(world.getMap().getTileAt(0, 0) instanceof Wall);
        assertTrue(world.getMap().getTileAt(0, 1) instanceof Entry);
        assertTrue(world.getMap().getTileAt(2, 1) instanceof Trap);
        assertTrue(world.getMap().getTileAt(4, 1) instanceof Exit);
        assertEquals(1, world.getCollectables().size());
        assertTrue(world.getCollectables().get(0) instanceof Key);
    }

    @Test
    void ignoresCommentsAndBlankLines() {
        List<String> lines = validMapLines();
        lines.add(0, "# sample map header");
        lines.add("");
        lines.set(2, "1,0 = 1 # wall comment");

        GameWorld world = parse(lines);
        assertEquals(5, world.getMap().getWidth());
    }

    @Test
    void rejectsMissingCell() {
        List<String> lines = validMapLines();
        lines.remove("3,1 = 0");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }

    @Test
    void rejectsUnknownTypeCode() {
        List<String> lines = validMapLines();
        lines.set(1, "1,0 = 42");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }

    @Test
    void rejectsDuplicateCoordinate() {
        List<String> lines = validMapLines();
        lines.add("1,0 = 0");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }

    @Test
    void rejectsMultipleEntries() {
        List<String> lines = validMapLines();
        lines.set(8, "3,1 = 2");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }

    @Test
    void rejectsMissingExit() {
        List<String> lines = validMapLines();
        lines.set(9, "4,1 = 1");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }

    @Test
    void rejectsInvalidCoordinateText() {
        List<String> lines = validMapLines();
        lines.set(1, "abc,0 = 1");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }

    @Test
    void rejectsNegativeCoordinate() {
        List<String> lines = validMapLines();
        lines.add("-1,0 = 1");
        assertThrows(BadFormatException.class, () -> parse(lines));
    }
}
