package de.tum.cit.fop.maze.objects.dynamicObjects.mobs;

import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;

/**
 * Represents a single behavior state of an enemy.
 * This interface is used in the State pattern to model enemy AI.
 * Each concrete state (Patrol, Chase, Search or Dead) defines how the enemy acts in that specific situation.
 *
 * @author Andrii Synelnyk
 */
public interface EnemyState {
    /**
     * Invoked when the enemy enters this state.
     * Used to perform any setup required for the state;
     *
     * @param enemy The enemy that is transitioning into this state
     */
    void enter(Enemy enemy);

    /**
     * Called once per frame to update this state's behavior.
     * Contains the main logic for the state, such as moving the enemy,
     * checking whether a state change should occur (for example, if the player is detected), and updating internal timers.
     *
     * @param enemy  The enemy currently in this state
     * @param level  The active game level (used for collision checks and pathfinding)
     * @param player The player entity, typically used as a target or for distance checks
     * @param dt     Time elapsed since the previous frame (delta time)
     */
    void update(Enemy enemy, Level level, Player player, float dt);

    /**
     * Invoked when the enemy leaves this state.
     * Used to clean up any state-specific datal;
     *
     * @param enemy Rhe enemy that is exiting this state
     */
    void exit(Enemy enemy);
}