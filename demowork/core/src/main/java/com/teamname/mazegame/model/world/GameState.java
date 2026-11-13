package com.teamname.mazegame.model.world;

import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.event.EventManager;
import com.teamname.mazegame.event.GameEvent;
import com.teamname.mazegame.event.GameEventType;

import java.util.HashMap;
import java.util.Map;

/**
 * Encapsulates mutable gameplay session statistics: lives, score, inventory, timers.
 */
public class GameState {
    private int lives;
    private int score;
    private boolean hasKey;
    private float elapsedTime;
    private int damageCount;
    private boolean isPaused;
    private boolean isGameOver;
    private boolean isVictory;

    public GameState() {
        reset();
    }

    public void reset() {
        this.lives = AppConfig.STARTING_LIVES;
        this.score = 0;
        this.hasKey = false;
        this.elapsedTime = 0.0f;
        this.damageCount = 0;
        this.isPaused = false;
        this.isGameOver = false;
        this.isVictory = false;
    }

    public void update(float delta) {
        if (!isPaused && !isGameOver && !isVictory) {
            elapsedTime += delta;
        }
    }

    public void takeDamage(int amount) {
        if (isGameOver || isVictory) return;
        lives = Math.max(0, lives - amount);
        damageCount += amount;

        Map<String, Object> data = new HashMap<>();
        data.put("livesRemaining", lives);
        data.put("damageAmount", amount);
        EventManager.getInstance().publish(new GameEvent(GameEventType.PLAYER_DAMAGED, data));

        if (lives <= 0) {
            isGameOver = true;
            Map<String, Object> defeatData = new HashMap<>();
            defeatData.put("finalScore", calculateFinalScore());
            defeatData.put("survivalTime", elapsedTime);
            EventManager.getInstance().publish(new GameEvent(GameEventType.PLAYER_DEFEATED, defeatData));
        }
    }

    public void collectKey() {
        if (!hasKey) {
            hasKey = true;
            score += 500;
            Map<String, Object> data = new HashMap<>();
            data.put("score", score);
            EventManager.getInstance().publish(new GameEvent(GameEventType.KEY_COLLECTED, data));
            EventManager.getInstance().publish(new GameEvent(GameEventType.EXIT_UNLOCKED, data));
        }
    }

    public void achieveVictory() {
        if (!isGameOver && !isVictory) {
            isVictory = true;
            int finalScore = calculateFinalScore();
            score = finalScore;
            Map<String, Object> data = new HashMap<>();
            data.put("finalScore", finalScore);
            data.put("completionTime", elapsedTime);
            data.put("livesRemaining", lives);
            EventManager.getInstance().publish(new GameEvent(GameEventType.LEVEL_COMPLETED, data));
        }
    }

    public int calculateFinalScore() {
        int base = 1000;
        int keyBonus = hasKey ? 500 : 0;
        int livesBonus = lives * 250;
        int timeBonus = Math.max(0, (int) (300.0f - elapsedTime));
        int damagePenalty = damageCount * 150;
        return Math.max(0, base + keyBonus + livesBonus + timeBonus - damagePenalty);
    }

    public int getLives() { return lives; }
    public int getScore() { return score; }
    public boolean hasKey() { return hasKey; }
    public float getElapsedTime() { return elapsedTime; }
    public int getDamageCount() { return damageCount; }
    public boolean isPaused() { return isPaused; }
    public void setPaused(boolean paused) { 
        this.isPaused = paused;
        EventManager.getInstance().publish(new GameEvent(paused ? GameEventType.GAME_PAUSED : GameEventType.GAME_RESUMED));
    }
    public boolean isGameOver() { return isGameOver; }
    public boolean isVictory() { return isVictory; }
}
