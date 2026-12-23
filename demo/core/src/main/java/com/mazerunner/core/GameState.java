package com.mazerunner.core;

/**
 * Possible states of the game while playing or in menus.
 *
 * @author Ali Hasanov
 */
public enum GameState {
    /** Normal gameplay where movement, timers, and enemies update. */
    RUNNING,

    /** Game is paused and timers are stopped. */
    PAUSED,

    /** Player reached an open exit and won. */
    VICTORY,

    /** Player lost all lives. */
    GAME_OVER,

    /** Game is back on the main menu. */
    MENU
}
