package de.tum.cit.fop.maze.map.tiles;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.map.TileType;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.traps.Trap;
import de.tum.cit.fop.maze.objects.traps.TrapType;
import de.tum.cit.fop.maze.objects.traps.trapTypes.*;
import de.tum.cit.fop.maze.utils.GameConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the lifecycle, rendering, and logic of all traps in the level.
 * It stores them in a HashMap which stores the index of a tile and a trap on it.
 * It renders floor and spawn trap on it.
 *
 * @author Andrii Synelnyk
 */
public class TrapManager implements TileManager {
    private final TextureRegion floorTexture;
    private TextureRegion[][] trapSprites;
    private final Level level;

    private final Map<Integer, Trap> traps = new HashMap<>(); // A HashMap that store to which tile trap is connected

    /**
     * Constructs a new TrapManager.
     *
     * @param floorTexture The texture used for the background floor.
     * @param level        The current level instance.
     */
    public TrapManager(TextureRegion floorTexture, Level level) {
        this.floorTexture = floorTexture;
        this.level = level;
    }

    /**
     * Loads trap textures from the asset manager and splits them into regions.
     * @param assetManager The game's asset manager.
     */
    public void loadAssets(AssetManager assetManager) {
        Texture texture = assetManager.get(GameConfig.FILE_TRAPS, Texture.class);
        this.trapSprites = TextureRegion.split(texture, 32, 32);
    }

    /**
     * Processes a tile during map generation to place a trap.
     * Spawns a random trap at the specified location.
     *
     * @param tileIndex The 1D index of the tile.
     * @param x         The x-coordinate.
     * @param y         The y-coordinate.
     * @param levelPos  The level's world position offset.
     * @return null
     */
    @Override
    public GameEntity process(int tileIndex, int x, int y, Vector2 levelPos) {
        Trap trap = spawnRandomTrap(levelPos.x + x, levelPos.y + y);

        traps.put(tileIndex, trap);
        return null;
    }

    /**
     * Restores a trap from a saved game state.
     * Replaces an existing trap at the specified index with the specific type stored in the save file.
     *
     * @param tileIndex The tile index of the trap.
     * @param savedType The type of the trap to restore.
     * @return The restored Trap object.
     */
    public Trap restoreTrap(int tileIndex, TrapType savedType) {
        Trap currentTrap = traps.get(tileIndex);

        // If the trap is missing or its type is different from the saved one
        if (currentTrap != null) {
            // We get the coordinates from the old trap
            float x = currentTrap.getX();
            float y = currentTrap.getY();

            Trap correctTrap = spawnTrapByType(x, y, savedType);

            traps.put(tileIndex, correctTrap);
            return correctTrap;
        }
        return null;
    }

    /**
     * Updates the trap logic at the specified grid coordinates.
     *
     * @param entities The list of game entities.
     * @param levelPos The world position offset of the level.
     * @param x        The x-coordinate of the tile.
     * @param y        The y-coordinate of the tile.
     */
    @Override public void update(List<GameEntity> entities, Vector2 levelPos, int x, int y) {
        int index = y * level.getWidth() + x;
        Trap trap = traps.get(index);
        if (trap != null) {
            Player player = level.findPlayer();
            if (player != null) {
                trap.update(player, Gdx.graphics.getDeltaTime());
            }
        }
    }

    /**
     * Renders the floor and trap located at the specified grid coordinates.
     *
     * @param spriteBatch The batch used for drawing.
     * @param levelPos    The level's world position.
     * @param x           The grid x-coordinate.
     * @param y           The grid y-coordinate.
     */
    @Override
    public void render(SpriteBatch spriteBatch, Vector2 levelPos, int x, int y) {
        // Draw floor under the trap
        spriteBatch.draw(floorTexture, x, y, GameConfig.UNIT_SCALE, GameConfig.UNIT_SCALE);

        int index = y * level.getWidth() + x;
        Trap trap = traps.get(index);

        trap.render(spriteBatch);
    }

    /**
     * Spawns a random trap at the given coordinates.
     *
     * @param x The world x-coordinate.
     * @param y The world y-coordinate.
     * @return The created Trap object.
     */
    public Trap spawnRandomTrap(float x, float y) {
        // Choose a random trap type
        TrapType[] types = TrapType.values();
        TrapType randomType = types[MathUtils.random(types.length - 1)];
        TextureRegion trapTexture = getTextureForType(randomType);

        return switch (randomType) {
            case Spike -> new SpikeTrap(x, y, trapTexture, trapSprites[1][1]);
            case Bounce -> new BounceTrap(x, y,  trapTexture, trapSprites[0][1]);
            case Hole -> new HoleTrap(x, y, trapTexture);
            case Inverse -> new InverseTrap(x, y, trapTexture);
            case Stun -> new StunTrap(x, y, trapTexture);
            default -> new SpikeTrap(x, y, trapTexture, trapSprites[1][1]);
        };
    }

    /**
     * Spawns a specific type of trap at the given coordinates.
     *
     * @param x    The world x-coordinate.
     * @param y    The world y-coordinate.
     * @param type The {@link TrapType} to spawn.
     * @return The created Trap object.
     */
    public Trap spawnTrapByType(float x, float y, TrapType type) {
        TextureRegion trapTexture = getTextureForType(type);

        return switch (type) {
            case Spike -> new SpikeTrap(x, y, trapTexture, trapSprites[1][1]);
            case Bounce -> new BounceTrap(x, y, trapTexture, trapSprites[0][1]);
            case Hole -> new HoleTrap(x, y, trapTexture);
            case Inverse -> new InverseTrap(x, y, trapTexture);
            case Stun -> new StunTrap(x, y, trapTexture);
            default -> new SpikeTrap(x, y, trapTexture, trapSprites[1][1]);
        };
    }

    /**
     *  Return the correct texture region from the sprite sheet based on the trap type.
     *
     * @param type The trap type.
     * @return The TextureRegion for the trap, or null if sprites aren't loaded.
     */
    private TextureRegion getTextureForType(TrapType type) {
        if (trapSprites == null || trapSprites.length == 0)
            return null;

        switch (type) {
            case Spike:
                return trapSprites[1][2];
            case Bounce:
                return trapSprites[0][0];
            case Hole:
                return trapSprites[0][2];
            case Inverse:
                return trapSprites[1][0];
            case Stun:
                return trapSprites[2][0];
            default:
                return trapSprites[1][2];
        }
    }

    public Map<Integer, Trap> getTraps() {
        return traps;
    }

    /**
     * Toggles collision hitbox rendering for all traps.
     * @param show true to show hitboxes, false to hide.
     */
    public void setTrapsShowHitbox(boolean show) {
        for (Trap trap : traps.values()) {
            trap.setShowHitbox(show);
        }
    }
}
