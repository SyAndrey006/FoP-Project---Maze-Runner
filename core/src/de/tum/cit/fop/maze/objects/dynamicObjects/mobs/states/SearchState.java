package de.tum.cit.fop.maze.objects.dynamicObjects.mobs.states;

import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.EnemyState;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;

/**
 * Represents the "Search" state of an enemy.
 * This state occurs when the enemy loses sight of the player.
 * The enemy moves to the last known player position (using A*) and searches for a duration.
 * If the player is not found, it returns to {@link PatrolState}.
 *
 * @author Andrii Synelnyk
 */
public class SearchState implements EnemyState {
    /**
     * Called when entering the search state.
     * Resets the search timer.
     *
     * @param enemy The enemy entity entering this state.
     */
    @Override
    public void enter(Enemy enemy) {
        enemy.setTimer(0);
    }

    /**
     * Updates the search logic every frame.
     * If the player is seen again, immediately switches back to {@link ChaseState}.
     * Moves towards the last known player position.
     * Once arrived and can't see returns to {@link PatrolState}..
     * If the timer expires returns to {@link PatrolState}.
     *
     * @param enemy  The enemy entity.
     * @param level  The current level instance.
     * @param player The player entity.
     * @param dt     Delta time since last frame.
     */
    @Override
    public void update(Enemy enemy, Level level, Player player, float dt) {
        if (enemy.canSeePlayer(level, player)) {
            enemy.changeState(new ChaseState());
            return;
        }

        if (enemy.getLastSeenPlayer() != null) {
            // Built a path to the last known location, if not built
            if (enemy.getPath() == null || enemy.getPath().isEmpty()) {
                enemy.calculatePathTo(level, enemy.getLastSeenPlayer());
            }

            enemy.moveAlongPath(enemy.getEnemyStats().runSpeed);

            // If path is done, and we are close to where the player was, but player isn't there
            if (enemy.getPath() == null || enemy.getPath().isEmpty()) {
                if (enemy.getPos().dst(enemy.getLastSeenPlayer()) < 0.5f) {
                    enemy.returnToPatrol(); // Give up immediately
                    return;
                }
            }

            // Timer for how much we search
            enemy.setTimer(enemy.getTimer() + dt);
            if (enemy.getTimer() > enemy.getEnemyStats().searchDuration) {
                enemy.returnToPatrol();
            }
        }
        else {
            enemy.returnToPatrol();
        }
    }

    /**
     * Called when exiting the search state.
     * @param enemy The enemy entity exiting this state.
     */
    @Override
    public void exit(Enemy enemy) {
    }

}
