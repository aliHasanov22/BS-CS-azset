package com.teamname.mazegame.audio;

public enum MusicTrack {
    MENU("audio/music_menu.wav"),
    GAMEPLAY("audio/music_gameplay.wav"),
    VICTORY("audio/music_victory.wav"),
    DEFEAT("audio/music_defeat.wav");

    private final String filePath;

    MusicTrack(String filePath) {
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }
}
