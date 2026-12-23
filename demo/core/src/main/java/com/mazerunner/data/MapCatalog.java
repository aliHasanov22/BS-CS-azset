package com.mazerunner.data;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.mazerunner.core.GameWorld;

/**
 * Scans the maps folder (or packaged JAR resources) and checks which
 * .properties map files are valid.
 *
 * @author Maryamkhanim Babayeva
 */
public final class MapCatalog {

    private MapCatalog() {
    }

    /**
     * Lists all .properties files in the maps folder or packaged JAR
     * along with their validation status.
     *
     * @return sorted list of MapInfo entries
     */
    public static List<MapInfo> listMaps() {
        List<MapInfo> results = new ArrayList<>();
        File folder = new File("maps");
        if (!folder.isDirectory()) {
            folder = new File("assets/maps");
        }
        if (!folder.isDirectory()) {
            folder = new File("../assets/maps");
        }
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.getName().endsWith(".properties")) {
                    try (InputStream in = new FileInputStream(file)) {
                        results.add(checkStream(file.getName(), in));
                    } catch (IOException e) {
                        results.add(new MapInfo(file.getName(), false, e.getMessage()));
                    }
                }
            }
        } else {
            readBundledMaps(results);
        }
        Collections.sort(results, new Comparator<MapInfo>() {
            @Override
            public int compare(MapInfo a, MapInfo b) {
                return a.getFileName().compareTo(b.getFileName());
            }
        });
        return results;
    }

    private static void readBundledMaps(List<MapInfo> results) {
        InputStream listStream = MapCatalog.class.getResourceAsStream("/assets.txt");
        if (listStream == null) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(listStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("maps/") && line.endsWith(".properties")) {
                    String name = line.substring(5);
                    try (InputStream mapIn = MapCatalog.class.getResourceAsStream("/" + line)) {
                        if (mapIn != null) {
                            results.add(checkStream(name, mapIn));
                        }
                    }
                }
            }
        } catch (IOException e) {
            // ignore broken bundled asset index
        }
    }

    /**
     * Returns the file names of all valid maps.
     *
     * @return list of valid map file names
     */
    public static List<String> listValidMapNames() {
        List<String> names = new ArrayList<>();
        for (MapInfo info : listMaps()) {
            if (info.isValid()) {
                names.add(info.getFileName());
            }
        }
        return names;
    }

    /**
     * Loads and validates one map file by name.
     *
     * @param fileName map file name
     * @return validated GameWorld
     * @throws BadFormatException if the map cannot be read or fails validation
     */
    public static GameWorld load(String fileName) {
        GameWorld world = new MapLoader().loadFromAssets(fileName);
        MapValidator.validate(world);
        return world;
    }

    /**
     * Checks a single map stream and returns whether it is valid.
     *
     * @param fileName map file name
     * @param in map input stream
     * @return validation result
     */
    public static MapInfo checkStream(String fileName, InputStream in) {
        try {
            GameWorld world = new MapLoader().read(in);
            MapValidator.validate(world);
            return new MapInfo(fileName, true, null);
        } catch (BadFormatException e) {
            return new MapInfo(fileName, false, e.getMessage());
        }
    }
}
