package de.tum.cit.fop.maze.objects.dynamicObjects.mobs.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.EnemyState;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.LootManager;
import de.tum.cit.fop.maze.objects.loot.LootType;

/**
 * Represents the "Dead" state of an enemy.
 * In this state, the enemy is inactive, drops loot, and waits for a respawn timer.
 * Once the timer expires, the enemy is revived and returns to {@link PatrolState}.
 *
 * @author Andrii Synelnyk
 */
public class DeadState implements EnemyState {
    /**
     * Called when the enemy dies.
     * Set lootdrop to false and respawn delay
     *
     * @param enemy The enemy entity entering this state.
     */
    @Override
    public void enter(Enemy enemy) {
        Gdx.app.log("Enemy", "Enemy died!");
        enemy.setTimer(enemy.getEnemyStats().respawnDelay);// We set our respawn delay (CD)
        // Loot generator
        enemy.setLootDropped(false);
    }

    /**
     * Updates the dead state logic every frame.
     * Updates the respawn timer.
     * Drops loot if it hasn't been dropped yet.
     * If respawn time has passed, revive the enemy.
     *
     * @param enemy  The enemy entity.
     * @param level  The current level instance.
     * @param player The player entity (unused here).
     * @param dt     Delta time since last frame.
     */
    @Override
    public void update(Enemy enemy, Level level, Player player, float dt) {
        enemy.setTimer(enemy.getTimer() - dt);

        if (!enemy.isLootDropped()) { // Check if loot isn't dropped, the call a function to drop it.
            if (level.getLootManager() != null) {
                dropLoot(enemy, level.getLootManager());
            }
            enemy.setLootDropped(true);
        }

        if (enemy.getTimer() <= 0) {
            revive(enemy);
            enemy.changeState(new PatrolState()); // Back to patrol
        }
    }

    /**
     * Revives the enemy.
     * Restores max health and teleports the enemy back to its original spawn position.
     *
     * @param enemy The enemy entity to revive.
     */
    public void revive(Enemy enemy) {
        enemy.getEnemyStats().currentHealth = enemy.getEnemyStats().maxHealth;
        enemy.getPos().set(enemy.getOriginalSpawnPos());
        enemy.getBasePos().set(enemy.getOriginalSpawnPos());

        Gdx.app.log("Enemy", "Enemy respawned!");
    }

    /**
     * Generates and drops loot at the enemy's position.
     * Always drops a Coin and Experience points.
     * Has 40% chance to drop: MedKit - 15%, EnergyDrink - 20%, ShieldGenerator - 5%.
     *
     * @param enemy       The enemy dropping the loot.
     * @param lootManager The manager responsible for spawning loot entities.
     */
    private void dropLoot(Enemy enemy, LootManager lootManager) {
        float dropX = enemy.getPos().x;
        float dropY = enemy.getPos().y;
        float offset = 0.125f; // A little offset so they won't lay in the same place

        // Random Loot
        float random = MathUtils.random(); // generate from 0.0 to 1.0

        if (random < 0.15f) { // 15% chance for a medkit
            lootManager.spawnLoot(dropX + offset, dropY - 2* offset, LootType.MedKit);
        }
        else if (random < 0.35f) { // 20% chance for an EnergyDrink
            lootManager.spawnLoot(dropX + offset, dropY - 2 *offset, LootType.EnergyDrink);
        }
        else if (random < 0.40f) { // 5% chance for a shield
            lootManager.spawnLoot(dropX + offset, dropY - 2 * offset, LootType.ShieldGenerator);
        }
        // 60% chance, nothing

        lootManager.spawnLoot(dropX - offset, dropY - 2 * offset, LootType.Coin); // Money

        lootManager.spawnLoot(dropX, dropY - offset, LootType.Exp, enemy.getEnemyStats().droppedEXP); // Exp

    }

    /**
     * Called when exiting the dead state.
     * @param enemy The enemy entity exiting this state.
     */
    @Override
    public void exit(Enemy enemy) {

    }


}
