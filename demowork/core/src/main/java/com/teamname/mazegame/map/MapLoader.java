package com.teamname.mazegame.map;

import com.badlogic.gdx.files.FileHandle;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Parses .properties map files into MapData objects.
 */
public class MapLoader {

    public MapData loadMap(FileHandle fileHandle) throws MapParseException {
        if (fileHandle == null || !fileHandle.exists()) {
            throw new MapParseException("Map file does not exist: " + (fileHandle != null ? fileHandle.path() : "null"));
        }

        Properties props = new Properties();
        try (InputStream in = fileHandle.read()) {
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new MapParseException("Failed to read properties file: " + fileHandle.name(), e);
        }

        String name = props.getProperty("map.name", fileHandle.nameWithoutExtension());
        String author = props.getProperty("map.author", "Unknown Author");

        String widthStr = props.getProperty("width");
        String heightStr = props.getProperty("height");

        if (widthStr == null || heightStr == null) {
            throw new MapParseException("Missing 'width' or 'height' property in " + fileHandle.name());
        }

        int width;
        int height;
        try {
            width = Integer.parseInt(widthStr.trim());
            height = Integer.parseInt(heightStr.trim());
        } catch (NumberFormatException e) {
            throw new MapParseException("Dimensions 'width' and 'height' must be valid integers.");
        }

        if (width < 5 || height < 5) {
            throw new MapParseException("Map dimensions (" + width + "x" + height + ") must be at least 5x5.");
        }

        int[][] grid = new int[height][width];

        for (int r = 0; r < height; r++) {
            String rowKey = "row." + r;
            String rowVal = props.getProperty(rowKey);
            if (rowVal == null) {
                throw new MapParseException("Missing row definition: '" + rowKey + "' in map file.");
            }

            String[] tokens = rowVal.split(",");
            if (tokens.length != width) {
                throw new MapParseException("Row " + r + " has " + tokens.length + " tokens, expected " + width);
            }

            for (int c = 0; c < width; c++) {
                String tokenStr = tokens[c].trim();
                int token;
                try {
                    token = Integer.parseInt(tokenStr);
                } catch (NumberFormatException e) {
                    throw new MapParseException("Non-numeric token '" + tokenStr + "' at row " + r + ", column " + c);
                }

                if (token < 0 || token > 5) {
                    throw new MapParseException("Token '" + token + "' at row " + r + ", column " + c + " out of range [0..5]");
                }
                grid[r][c] = token;
            }
        }

        return new MapData(name, author, width, height, grid);
    }
}
