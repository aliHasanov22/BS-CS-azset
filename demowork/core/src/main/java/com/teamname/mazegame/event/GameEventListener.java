package com.teamname.mazegame.event;

@FunctionalInterface
public interface GameEventListener {
    void onGameEvent(GameEvent event);
}
