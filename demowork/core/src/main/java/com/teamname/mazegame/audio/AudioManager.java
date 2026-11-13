package com.teamname.mazegame.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;
import com.teamname.mazegame.event.EventManager;
import com.teamname.mazegame.event.GameEvent;
import com.teamname.mazegame.event.GameEventListener;
import com.teamname.mazegame.event.GameEventType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Centralized audio engine managing background music streams and sound effects.
 */
public class AudioManager implements Disposable, GameEventListener {
    private static AudioManager instance;

    private final Map<SoundId, Sound> soundCache = new EnumMap<>(SoundId.class);
    private final Map<MusicTrack, Music> musicCache = new EnumMap<>(MusicTrack.class);

    private Music currentMusic;
    private MusicTrack currentTrack;
    private float masterMusicVolume = 0.65f;
    private float masterSfxVolume = 0.85f;
    private boolean enabled = true;

    private AudioManager() {
        registerEvents();
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    private void registerEvents() {
        EventManager em = EventManager.getInstance();
        em.subscribe(GameEventType.PLAYER_DAMAGED, this);
        em.subscribe(GameEventType.KEY_COLLECTED, this);
        em.subscribe(GameEventType.EXIT_UNLOCKED, this);
        em.subscribe(GameEventType.TRAP_TRIGGERED, this);
        em.subscribe(GameEventType.LEVEL_COMPLETED, this);
        em.subscribe(GameEventType.PLAYER_DEFEATED, this);
        em.subscribe(GameEventType.GAME_PAUSED, this);
        em.subscribe(GameEventType.GAME_RESUMED, this);
    }

    @Override
    public void onGameEvent(GameEvent event) {
        if (!enabled) return;

        switch (event.getType()) {
            case PLAYER_DAMAGED:
                playSound(SoundId.HURT);
                break;
            case KEY_COLLECTED:
                playSound(SoundId.KEY);
                break;
            case EXIT_UNLOCKED:
                playSound(SoundId.UNLOCK);
                break;
            case TRAP_TRIGGERED:
                playSound(SoundId.TRAP);
                break;
            case LEVEL_COMPLETED:
                playMusic(MusicTrack.VICTORY, false);
                break;
            case PLAYER_DEFEATED:
                playMusic(MusicTrack.DEFEAT, false);
                break;
            case GAME_PAUSED:
                if (currentMusic != null && currentMusic.isPlaying()) {
                    currentMusic.setVolume(masterMusicVolume * 0.25f);
                }
                break;
            case GAME_RESUMED:
                if (currentMusic != null && currentMusic.isPlaying()) {
                    currentMusic.setVolume(masterMusicVolume);
                }
                break;
            default:
                break;
        }
    }

    public void playSound(SoundId soundId) {
        if (!enabled || soundId == null) return;
        try {
            Sound sound = soundCache.get(soundId);
            if (sound == null) {
                if (Gdx.files.internal(soundId.getFilePath()).exists()) {
                    sound = Gdx.audio.newSound(Gdx.files.internal(soundId.getFilePath()));
                    soundCache.put(soundId, sound);
                }
            }
            if (sound != null) {
                sound.play(masterSfxVolume);
            }
        } catch (Exception ignored) {
            // Audio loading error fallback (e.g. headless or missing device)
        }
    }

    public void playMusic(MusicTrack track, boolean loop) {
        if (!enabled || track == null) return;
        if (currentTrack == track && currentMusic != null && currentMusic.isPlaying()) {
            return;
        }

        try {
            if (currentMusic != null) {
                currentMusic.stop();
            }

            Music music = musicCache.get(track);
            if (music == null) {
                if (Gdx.files.internal(track.getFilePath()).exists()) {
                    music = Gdx.audio.newMusic(Gdx.files.internal(track.getFilePath()));
                    musicCache.put(track, music);
                }
            }

            if (music != null) {
                currentMusic = music;
                currentTrack = track;
                currentMusic.setLooping(loop);
                currentMusic.setVolume(masterMusicVolume);
                currentMusic.play();
            }
        } catch (Exception ignored) {
            // Audio fallback
        }
    }

    public void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic = null;
            currentTrack = null;
        }
    }

    @Override
    public void dispose() {
        EventManager.getInstance().unsubscribe(GameEventType.PLAYER_DAMAGED, this);
        EventManager.getInstance().unsubscribe(GameEventType.KEY_COLLECTED, this);
        EventManager.getInstance().unsubscribe(GameEventType.EXIT_UNLOCKED, this);
        EventManager.getInstance().unsubscribe(GameEventType.TRAP_TRIGGERED, this);
        EventManager.getInstance().unsubscribe(GameEventType.LEVEL_COMPLETED, this);
        EventManager.getInstance().unsubscribe(GameEventType.PLAYER_DEFEATED, this);
        EventManager.getInstance().unsubscribe(GameEventType.GAME_PAUSED, this);
        EventManager.getInstance().unsubscribe(GameEventType.GAME_RESUMED, this);

        for (Sound sound : soundCache.values()) {
            sound.dispose();
        }
        soundCache.clear();

        for (Music music : musicCache.values()) {
            music.dispose();
        }
        musicCache.clear();
        currentMusic = null;
    }
}
