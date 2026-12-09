package com.mazerunner.data;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.mazerunner.core.GameWorld;

/**
 * Unit tests for scanning shipped maps and rejecting broken map files.
 *
 * @author Maryamkhanim Babayeva
 */
class MapCatalogTest {

    @Test
    void shippedMapsAreFoundAndValid() {
        List<String> validNames = MapCatalog.listValidMapNames();
        assertEquals(4, validNames.size());
        assertTrue(validNames.contains("level-1.properties"));
        assertTrue(validNames.contains("level-2.properties"));
        assertTrue(validNames.contains("level-3.properties"));
        assertTrue(validNames.contains("level-4.properties"));

        for (String name : validNames) {
            GameWorld world = MapCatalog.load(name);
            assertNotNull(world.getPlayer());
        }
    }

    @Test
    void brokenResourceMapsAreMarkedInvalid() throws IOException {
        String[] brokenFiles = {
                "broken_01_exit_blocked.properties",
                "broken_02_key_walled_off.properties",
                "broken_03_unknown_type.properties"
        };
        for (String name : brokenFiles) {
            try (InputStream in = MapCatalogTest.class.getResourceAsStream("/invalid/" + name)) {
                assertNotNull(in, "Missing test map: " + name);
                MapInfo info = MapCatalog.checkStream(name, in);
                assertFalse(info.isValid(), "Expected invalid map: " + name);
                assertNotNull(info.getErrorMessage());
            }
        }
    }
}
