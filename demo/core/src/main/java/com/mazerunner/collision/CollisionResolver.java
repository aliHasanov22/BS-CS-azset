package com.mazerunner.collision;

import java.util.ArrayList;

import com.mazerunner.core.GameState;
import com.mazerunner.core.GameWorld;
import com.mazerunner.entities.Collectable;
import com.mazerunner.entities.Damaging;
import com.mazerunner.entities.Enemy;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.GameObject;
import com.mazerunner.entities.Player;

/**
 * Checks collisions on the player's cell: item pickups, trap or enemy hits,
 * and reaching an open exit. Uses a 1 second cooldown so one hit only takes 1 life.
 * Ali Hasanov wrote the collision and cooldown rules; Murad Macidzade added
 * the active damage check for TimedSpikeTrap.
 *
 * @author Ali Hasanov
 * @author Murad Macidzade
 */
public class CollisionResolver {

    /** Cooldown in seconds after taking damage. */
    public static final float HIT_COOLDOWN_SECONDS = 1.0f;

    private float cooldownRemaining;
    private GameObject lastHazard;

    /**
     * Creates a collision resolver with zero cooldown.
     */
    public CollisionResolver() {
    }

    /**
     * Counts down the hit cooldown timer.
     *
     * @param deltaSeconds frame time in seconds
     */
    public void update(float deltaSeconds) {
        cooldownRemaining = Math.max(0, cooldownRemaining - deltaSeconds);
    }

    /**
     * Handles pickups, hazard damage, and exit victory on the player's cell.
     *
     * @param world current game world
     */
    public void resolve(GameWorld world) {
        if (world.getState() != GameState.RUNNING) {
            return;
        }
        Player player = world.getPlayer();

        // 1. pick up items on the player's cell
        ArrayList<GameObject> pickedUp = new ArrayList<>();
        for (GameObject item : world.getCollectables()) {
            if (player.collidesWith(item)) {
                ((Collectable) item).collect(world, player);
                pickedUp.add(item);
            }
        }
        for (GameObject item : pickedUp) {
            world.removeCollectable(item);
        }

        // 2. find any active enemy or trap on the player's cell
        GameObject hit = null;
        for (Enemy enemy : world.getMap().getEnemies()) {
            if (enemy.getDamageAmount() > 0 && player.collidesWith(enemy)) {
                hit = enemy;
                break;
            }
        }
        GameObject tile = world.getMap().getTileAt(player.getX(), player.getY());
        if (hit == null && tile instanceof Damaging && ((Damaging) tile).getDamageAmount() > 0) {
            hit = tile;
        }

        // 3. damage only on a new contact and when cooldown is over
        if (hit == null) {
            lastHazard = null;
        } else if (hit != lastHazard) {
            lastHazard = hit;
            if (cooldownRemaining <= 0) {
                world.damagePlayer((Damaging) hit, hit.getPosition(), hit.getClass().getSimpleName());
                cooldownRemaining = HIT_COOLDOWN_SECONDS;
            }
        }

        // 4. win when standing on an exit with a key
        if (tile instanceof Exit && player.hasKey()) {
            world.finishVictory();
        }
    }

    /**
     * Clears the hit cooldown and last hazard contact when restarting a game.
     */
    public void reset() {
        cooldownRemaining = 0;
        lastHazard = null;
    }

    /**
     * Gets how many seconds of hit cooldown are left.
     *
     * @return remaining cooldown in seconds
     */
    public float getCooldownRemaining() {
        return cooldownRemaining;
    }
}
