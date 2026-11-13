package com.teamname.mazegame.audio;

public enum SoundId {
    HURT("audio/sfx_hurt.wav"),
    KEY("audio/sfx_key.wav"),
    UNLOCK("audio/sfx_unlock.wav"),
    TRAP("audio/sfx_trap.wav"),
    CLICK("audio/sfx_click.wav");

    private final String filePath;

    SoundId(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }
}
