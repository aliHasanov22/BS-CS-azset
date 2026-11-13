package com.teamname.mazegame;

import com.teamname.mazegame.map.MapData;
import com.teamname.mazegame.map.MapValidator;
import com.teamname.mazegame.map.ValidationReport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MapValidationTest {
    private MapValidator validator;

    @BeforeEach
    public void setUp() {
        validator = new MapValidator();
    }

    @Test
    public void testValidMapPassesValidationAndBfs() {
        // Construct standard valid 7x6 map
        // 0: empty, 1: wall, 2: spawn, 3: key, 4: exit, 5: hazard
        int[][] grid = {
            {1, 1, 1, 1, 1, 1, 1},
            {1, 2, 0, 0, 0, 3, 1},
            {1, 0, 1, 1, 0, 0, 1},
            {1, 0, 5, 0, 0, 4, 1},
            {1, 0, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1}
        };

        MapData data = new MapData("Valid Test Map", "Tester", 7, 6, grid);
        ValidationReport report = validator.validate(data);

        assertTrue(report.isValid(), "Valid map should pass validation.");
        assertTrue(report.isPathSolvable(), "BFS should verify player can reach key, and key can reach exit.");
        assertEquals(0, report.getErrors().size(), "There should be no errors.");
    }

    @Test
    public void testMissingSpawnFailsValidation() {
        int[][] grid = {
            {1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 0, 3, 1}, // No Token 2
            {1, 0, 1, 1, 0, 0, 1},
            {1, 0, 0, 0, 0, 4, 1},
            {1, 1, 1, 1, 1, 1, 1}
        };

        MapData data = new MapData("No Spawn Map", "Tester", 7, 5, grid);
        ValidationReport report = validator.validate(data);

        assertFalse(report.isValid(), "Map missing spawn must fail validation.");
        assertFalse(report.isPathSolvable(), "Unsolvable because no spawn exists.");
        assertTrue(report.getErrors().stream().anyMatch(e -> e.contains("Missing player spawn")));
    }

    @Test
    public void testMissingExitFailsValidation() {
        int[][] grid = {
            {1, 1, 1, 1, 1, 1, 1},
            {1, 2, 0, 0, 0, 3, 1},
            {1, 0, 1, 1, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 1}, // No Token 4
            {1, 1, 1, 1, 1, 1, 1}
        };

        MapData data = new MapData("No Exit Map", "Tester", 7, 5, grid);
        ValidationReport report = validator.validate(data);

        assertFalse(report.isValid(), "Map missing exit must fail validation.");
        assertTrue(report.getErrors().stream().anyMatch(e -> e.contains("Missing locked exit portal")));
    }

    @Test
    public void testMissingKeyFailsValidation() {
        int[][] grid = {
            {1, 1, 1, 1, 1, 1, 1},
            {1, 2, 0, 0, 0, 0, 1}, // No Token 3
            {1, 0, 1, 1, 0, 0, 1},
            {1, 0, 0, 0, 0, 4, 1},
            {1, 1, 1, 1, 1, 1, 1}
        };

        MapData data = new MapData("No Key Map", "Tester", 7, 5, grid);
        ValidationReport report = validator.validate(data);

        assertFalse(report.isValid(), "Map missing key must fail validation.");
        assertTrue(report.getErrors().stream().anyMatch(e -> e.contains("Missing collectible Sunstone Key")));
    }

    @Test
    public void testWalledOffKeyFailsBfsReachability() {
        // Enclose key inside solid walls (1)
        int[][] grid = {
            {1, 1, 1, 1, 1, 1, 1, 1},
            {1, 2, 0, 0, 1, 1, 1, 1},
            {1, 0, 0, 0, 1, 3, 1, 1}, // Key sealed at (5, 2)
            {1, 0, 0, 0, 1, 1, 1, 1},
            {1, 0, 0, 0, 0, 0, 4, 1},
            {1, 1, 1, 1, 1, 1, 1, 1}
        };

        MapData data = new MapData("Sealed Key Map", "Tester", 8, 6, grid);
        ValidationReport report = validator.validate(data);

        assertFalse(report.isValid(), "Map with sealed key must fail validation.");
        assertFalse(report.isPathSolvable(), "Path to key must be reported unreachable.");
        assertTrue(report.getErrors().stream().anyMatch(e -> e.contains("Topological Solvability Failure")));
    }
}
