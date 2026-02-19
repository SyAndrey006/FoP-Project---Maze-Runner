package de.tum.cit.fop.maze.save;

import de.tum.cit.fop.maze.GameState;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.loot.Loot;
import de.tum.cit.fop.maze.objects.loot.LootType;
import de.tum.cit.fop.maze.objects.traps.Trap;
import de.tum.cit.fop.maze.objects.traps.TrapType;
import de.tum.cit.fop.maze.save.helpers.*;

import java.util.ArrayList;
import java.util.Map;

/**
 * Holds the detailed state of a game level at a specific point in time.
 * Contains the random seed, player data, and lists of all objects: enemies, traps, loot on the level.
 *
 * @author Andrii Synelnyk
 */
public class SaveData {
    public long seed; // Seed for survival game
    public PlayerSaveData playerData; // Players data.
    public ArrayList<EnemySaveData> enemies = new ArrayList<>(); // List of all enemies on the level.
    public ArrayList<TrapSaveData> traps = new ArrayList<>(); // List of all traps on the level.
    public ArrayList<LootSaveData> loot = new ArrayList<>(); // List of all not picked loot on the level.

    /**
     * Default constructor.
     */
    public SaveData() {}

    /**
     * Copy constructor. Creates a deep copy of the save data.
     * @param other The SaveData object to copy.
     */
    public SaveData(SaveData other) {
        this.seed = other.seed;
        this.playerData = new PlayerSaveData(other.playerData);
        this.enemies = new ArrayList<>(other.enemies);
        this.traps = new ArrayList<>(other.traps);
        this.loot = new ArrayList<>(other.loot);
    }

    /**
     * Captures the current state of all game entities.
     * Iterates through the player, enemies, traps, and loot in the GameState and store them in respected saveData helpers.
     *
     * @param gameState The GameState to capture.
     * @return A populated data object.
     */
    public static SaveData saveFrom(GameState gameState){
        SaveData data = new SaveData();

        data.seed = gameState.getSeed();
        data.playerData = PlayerSaveData.saveFrom(gameState.getPlayerEntity()); // Save player

        // Save enemies
        for (GameEntity entity : gameState.getGameEntities()) {
            if (entity instanceof Enemy) {
                data.enemies.add(EnemySaveData.saveFrom((Enemy) entity));
            }
        }

        Level level = gameState.getCurrentLevel();
        // Save Traps
        Map<Integer, Trap> trapsMap = level.getTrapManager().getTraps();
        for (Map.Entry<Integer, Trap> entry : trapsMap.entrySet()) {
            data.traps.add(TrapSaveData.saveFrom(entry.getKey(), entry.getValue()));
        }

        for (Loot item : level.getLootManager().getItems()) {
            data.loot.add(LootSaveData.saveFrom(item));
        }

        return data;

    }

    /**
     * Restores the game state from this data.
     * Updates the player, enemies, traps, and respawns loot items in the current GameState.
     *
     * @param gameState The GameState to restore to.
     */
    public void saveTo(GameState gameState) {
        // Restore Player
        this.playerData.saveTo(gameState.getPlayerEntity());

        // Restore Enemies
        int enemyIndex = 0;
        for (GameEntity entity : gameState.getGameEntities()) {
            if (entity instanceof Enemy enemy) {
                enemies.get(enemyIndex).saveTo(enemy);
                enemyIndex++;
            }
        }

        Level level = gameState.getCurrentLevel();
        // Restore Traps
        for (TrapSaveData trapData : this.traps) {
            Trap trap = level.getTrapManager().restoreTrap(trapData.index, TrapType.valueOf(trapData.typeName));
            trapData.saveTo(trap);
        }

        // Restore loot
        level.getLootManager().getItems().clear();
        for (LootSaveData lootData : this.loot) {
            level.getLootManager().spawnLoot(lootData.x, lootData.y, LootType.valueOf(lootData.type), lootData.amount);
        }
    }
}
