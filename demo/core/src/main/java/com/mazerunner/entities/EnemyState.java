package com.mazerunner.entities;

/**
 * States for the enemy AI.
 *
 * @author Murad Macidzade
 */
public enum EnemyState {
    /** Walks around normal patrol directions when the player is far. */
    PATROL,
    /** Chases the player when close. */
    ATTACK,
    /** Runs away if the player has an active shield. */
    EVADE,
    /** Walks back to its starting cell. */
    RETREAT
}
