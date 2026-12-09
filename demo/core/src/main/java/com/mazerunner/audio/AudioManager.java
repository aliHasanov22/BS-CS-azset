package com.mazerunner.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

/**
 * Loads and controls the three background music tracks and four sound effects.
 * <p>
 * Asmar Yariyeva wrote the music and sound loading, playback, pause-position resume,
 * volume clamping, and disposal. Ali Hasanov added the {@code isPlaying()} check in
 * {@link #playMenuMusic()} during screen integration.
 *
 * @author Asmar Yariyeva
 * @author Ali Hasanov
 */
public class AudioManager implements Disposable {

    private final Music menuMusic;
    private final Music gameplayMusic;
    private final Music pauseMusic;

    private final Sound lifeLostSound;
    private final Sound keyCollectedSound;
    private final Sound victorySound;
    private final Sound gameOverSound;

    private Music currentMusic;
    private Music previousMusic;
    private float previousMusicPosition = 0f;
    private float musicVolume = 0.45f;
    private float soundVolume = 0.75f;

    /**
     * Loads all music tracks and sound effects from internal assets.
     */
    public AudioManager() {
        menuMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/menu.wav"));
        gameplayMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/gameplay.wav"));
        pauseMusic = Gdx.audio.newMusic(Gdx.files.internal("audio/pause.wav"));

        lifeLostSound = Gdx.audio.newSound(Gdx.files.internal("audio/life_lost.wav"));
        keyCollectedSound = Gdx.audio.newSound(Gdx.files.internal("audio/key_collected.wav"));
        victorySound = Gdx.audio.newSound(Gdx.files.internal("audio/victory.wav"));
        gameOverSound = Gdx.audio.newSound(Gdx.files.internal("audio/game_over.wav"));
    }

    /**
     * Plays and loops the menu background track.
     */
    public void playMenuMusic() {
        previousMusic = null;
        // Added by Ali Hasanov so menu music keeps playing across menu sub-screens
        if (currentMusic == menuMusic && menuMusic.isPlaying()) {
            return;
        }
        playMusic(menuMusic);
    }

    /**
     * Plays and loops the gameplay background track.
     */
    public void playGameplayMusic() {
        previousMusic = null;
        playMusic(gameplayMusic);
    }

    /**
     * Remembers the active track position and switches to the pause track.
     */
    public void playPauseMusic() {
        if (currentMusic == pauseMusic) {
            return;
        }
        if (currentMusic != null) {
            previousMusic = currentMusic;
            previousMusicPosition = currentMusic.getPosition();
        }
        playMusic(pauseMusic);
    }

    /**
     * Stops pause music and resumes the previous track from its saved position.
     */
    public void resumePreviousMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
        }
        if (previousMusic != null) {
            currentMusic = previousMusic;
            currentMusic.setLooping(true);
            currentMusic.setVolume(musicVolume);
            currentMusic.setPosition(previousMusicPosition);
            currentMusic.play();
        } else {
            currentMusic = null;
        }
        previousMusic = null;
    }

    /**
     * Stops any currently playing background music.
     */
    public void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic = null;
        }
        previousMusic = null;
    }

    /**
     * Plays the sound effect for losing a life.
     */
    public void playLifeLost() {
        lifeLostSound.play(soundVolume);
    }

    /**
     * Plays the sound effect for collecting a key.
     */
    public void playKeyCollected() {
        keyCollectedSound.play(soundVolume);
    }

    /**
     * Plays the victory sound effect.
     */
    public void playVictory() {
        victorySound.play(soundVolume);
    }

    /**
     * Plays the game-over sound effect.
     */
    public void playGameOver() {
        gameOverSound.play(soundVolume);
    }

    /**
     * Sets background music volume, clamped between 0 and 1.
     *
     * @param volume target music volume
     */
    public void setMusicVolume(float volume) {
        musicVolume = clampVolume(volume);
        menuMusic.setVolume(musicVolume);
        gameplayMusic.setVolume(musicVolume);
        pauseMusic.setVolume(musicVolume);
    }

    /**
     * Sets sound-effect volume, clamped between 0 and 1.
     *
     * @param volume target sound volume
     */
    public void setSoundVolume(float volume) {
        soundVolume = clampVolume(volume);
    }

    private float clampVolume(float volume) {
        return Math.max(0f, Math.min(1f, volume));
    }

    private void playMusic(Music music) {
        if (currentMusic != null) {
            currentMusic.stop();
        }
        currentMusic = music;
        currentMusic.setLooping(true);
        currentMusic.setVolume(musicVolume);
        currentMusic.play();
    }

    @Override
    public void dispose() {
        menuMusic.dispose();
        gameplayMusic.dispose();
        pauseMusic.dispose();

        lifeLostSound.dispose();
        keyCollectedSound.dispose();
        victorySound.dispose();
        gameOverSound.dispose();
    }
}
