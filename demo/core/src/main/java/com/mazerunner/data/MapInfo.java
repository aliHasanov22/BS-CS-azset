package com.mazerunner.data;

/**
 * Stores the validation result for a single map file found in the maps folder.
 *
 * @author Maryamkhanim Babayeva
 */
public final class MapInfo {

    private final String fileName;
    private final boolean valid;
    private final String errorMessage;

    /**
     * Creates a validation entry for one map file.
     *
     * @param fileName     name of the .properties file
     * @param valid        true if the map passed parsing and validation
     * @param errorMessage reason why validation failed, or null when valid
     */
    public MapInfo(String fileName, boolean valid, String errorMessage) {
        this.fileName = fileName;
        this.valid = valid;
        this.errorMessage = errorMessage;
    }

    /**
     * Returns the map file name.
     *
     * @return file name such as "level-1.properties"
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * Checks whether this map file is valid and playable.
     *
     * @return true if valid
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Returns the validation error message when the map is invalid.
     *
     * @return error message, or null if the map is valid
     */
    public String getErrorMessage() {
        return errorMessage;
    }
}
