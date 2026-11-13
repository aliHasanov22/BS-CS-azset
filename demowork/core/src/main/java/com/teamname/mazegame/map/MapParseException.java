package com.teamname.mazegame.map;

public class MapParseException extends Exception {
    public MapParseException(String message) {
        super(message);
    }

    public MapParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
