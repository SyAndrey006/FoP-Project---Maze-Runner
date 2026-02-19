package de.tum.cit.fop.maze.objects.dynamicObjects.mobs.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.EnemyState;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;

/**
 * Represents the "Patrol" state of an enemy.
 * In this state, the enemy wanders around its base position.
 * It picks random valid points within a radius and moves towards them.
 * If it sees the player, it changes to {@link ChaseState}.
 *
 * @author Andrii Synelnyk
 */
public class PatrolState implements EnemyState {
    /**
     * Called when entering the patrol state.
     * @param enemy The enemy entity entering this state.
     */
    @Override
    public void enter(Enemy enemy) {
    }

    /**
     * Updates the patrol logic every frame.
     * Checks for player visibility. If it sees him, switches to {@link ChaseState}.
     * Checks if the enemy is stuck while moving. If yes, resets the path.
     * If there is no path, waits for a timer and then selects a new random patrol target.
     * Moves the enemy along the path.
     *
     * @param enemy  The enemy entity.
     * @param level  The current level instance.
     * @param player The player entity.
     * @param dt     Delta time since last frame.
     */
    @Override
    public void update(Enemy enemy, Level level, Player player, float dt){
        if (enemy.canSeePlayer(level, player)) {
            enemy.setLastSeenPlayer(new Vector2(player.getPos()));
            enemy.changeState(new ChaseState());
            return;
        }

        // If we have a path but aren't moving, force a reset
        if (enemy.getPath() != null && !enemy.getPath().isEmpty() && enemy.checkIfStuck(dt)) {
            Gdx.app.log("Enemy", "Patrol stuck! Resetting path.");
            enemy.setPath(null);
            enemy.setTimer(0);
        }

        // If no path, wait then find a new random point
        if (enemy.getPath() == null || enemy.getPath().isEmpty()) {
            enemy.setTimer(enemy.getTimer() - dt);
            if (enemy.getTimer() <= 0) {
                Vector2 target = getNewPatrolTarget(enemy,level); // new patrol point
                if (target != null) {
                    enemy.calculatePathTo(level, target);
                }
                enemy.setTimer(enemy.getEnemyStats().patrolPause);
            }
        }
        enemy.moveAlongPath(enemy.getEnemyStats().patrolSpeed);
    }

    /**
     * Finds a new valid random target position for patrolling.
     * Tries up to 5 times to find a non-solid tile within the patrol radius relative to the base position.
     *
     * @param enemy The enemy entity.
     * @param level The level map to check for valid tiles.
     * @return {@link Vector2} if found or NULL if not found
     */
    private Vector2 getNewPatrolTarget(Enemy enemy,Level level) {
        float r = enemy.getEnemyStats().patrolRadius;
        for (int i = 0; i < 5; i++) {
            Vector2 centerOfBase = enemy.getBasePos().cpy();
            centerOfBase.add(0.5f, 0.5f);
            Vector2 target = centerOfBase.add(MathUtils.random(-r, r), MathUtils.random(-r, r));
            if (isValidPoint(level, target)) {
                return target;
            }
        }
        return null;
    }

    /**
     * Checks if a specific point is valid for movement.
     * A point is valid if it is within map bounds and not a solid wall.
     *
     * @param level The level map.
     * @param p     The point to check.
     * @return true if the point is valid, false otherwise.
     */
    private boolean isValidPoint(Level level, Vector2 p) {
        if (p.x < 0 || p.y < 0 || p.x >= level.getWidth() || p.y >= level.getHeight()) {
            return false;
        }

        return !level.getTile((int) p.x, (int) p.y).isSolid();
    }

    /**
     * Called when exiting the patrol state.
     * @param enemy The enemy entity exiting this state.
     */
    @Override
    public void exit(Enemy enemy) {
    }

}
