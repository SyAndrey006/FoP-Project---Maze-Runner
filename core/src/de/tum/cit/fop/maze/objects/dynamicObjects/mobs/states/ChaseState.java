package de.tum.cit.fop.maze.objects.dynamicObjects.mobs.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.EnemyState;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;

/**
 * Represents the "Chase" state of an enemy.
 * In this state, the enemy actively pursues the player.
 * It uses a direct line-of-sight movement (Plan B) when possible,
 * but switches to A* pathfinding (Plan A) if it gets stuck behind obstacles.
 * If the player is lost, it changes to the {@link SearchState}.
 *
 * @author Andrii Synelnyk
 */
public class ChaseState implements EnemyState {
    /**
     * Called when entering the chase state.
     * Resets pathfinding flag and path.
     *
     * @param enemy The enemy entity entering this state.
     */
    @Override
    public void enter(Enemy enemy) {
        enemy.setUsingPath(false);
        enemy.setPath(null);
    }

    /**
     * Updates the chase logic every frame.
     * Updates the last known player position.
     * Checks if the enemy is stuck. If stuck and the player is visible, calculates a path (A*).
     * Moves of the enemy:
     * (Plan A): Follows the path nodes.
     * (Plan B): Moves directly towards the player's vector.
     * Changes to {@link SearchState} if the player is no longer visible.
     *
     * @param enemy  The enemy entity.
     * @param level  The current level instance.
     * @param player The target player.
     * @param dt     Delta time since last frame.
     */
    @Override
    public void update(Enemy enemy, Level level, Player player, float dt) {
        enemy.setLastSeenPlayer(new Vector2(player.getHitbox().x, player.getHitbox().y));
        boolean seePlayer = enemy.canSeePlayer(level, player);

        if (!enemy.isUsingPath() && seePlayer && enemy.checkIfStuck(dt)) {
            Gdx.app.log("Enemy", "Chase stuck! Switching to A*.");
            enemy.calculatePathTo(level, enemy.getLastSeenPlayer());
            if (enemy.getPath() != null && !enemy.getPath().isEmpty()) {
                enemy.setUsingPath(true);
            }
        }

        // Movement logic
        if (enemy.isUsingPath()) {
            // Plan A. Bypassing an obstacle
            enemy.moveAlongPath(enemy.getEnemyStats().runSpeed);

            if (enemy.getPath() == null || enemy.getPath().isEmpty()) {
                enemy.setUsingPath(false); // Path finished, switch back to direct chase
            }

            // If we are very close to the player, ignore the rest of the path and go direct
            if (enemy.getPos().dst(enemy.getLastSeenPlayer()) < 1.0f) {
                enemy.setUsingPath(false);
            }
        }
        else {
            // Plan B. Just chase
            if (seePlayer) {
                Vector2 dir = enemy.getLastSeenPlayer().cpy().sub(enemy.getPos()).nor();
                enemy.getVel().set(dir).scl(enemy.getEnemyStats().runSpeed);
            }
            else {
                // If player lost, switch to searching the last known location
                enemy.changeState((EnemyState) new SearchState());
            }
        }
    }

    /**
     * Called when exiting the chase state.
     * @param enemy The enemy entity exiting this state.
     */
    @Override
    public void exit(Enemy enemy) {
    }
}
