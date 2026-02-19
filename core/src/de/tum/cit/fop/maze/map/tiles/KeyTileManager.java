package de.tum.cit.fop.maze.map.tiles;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.map.TileType;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.loot.Loot;
import de.tum.cit.fop.maze.objects.loot.LootManager;
import de.tum.cit.fop.maze.objects.loot.LootType;
import de.tum.cit.fop.maze.objects.loot.lootType.Key;
import de.tum.cit.fop.maze.utils.GameConfig;

import java.util.List;

/**
 * Manages the tile logic and rendering for the Key item location.
 * It handles loot spawning via lootManager.
 *
 * @author Andrii Synelnyk
 */
public class KeyTileManager implements TileManager {
    private final TextureRegion floorTexture;
    private final TextureRegion pedestalTexture;
    private final LootManager lootManager;


    /**
     * Constructs a new KeyTileManager.
     *
     * @param floorTexture    The texture region for the floor background.
     * @param pedestalTexture The texture region for the pedestal.
     * @param manager         The {@link LootManager} instance used to spawn and track the key.
     */
    public KeyTileManager(TextureRegion floorTexture, TextureRegion pedestalTexture, LootManager manager) {
        this.floorTexture = floorTexture;
        this.pedestalTexture = pedestalTexture;
        this.lootManager = manager;
    }

    /**
     * Processes the key tile during map generation.
     * Spawns a {@link Key} loot item at the calculated world position with a slight vertical offset.
     *
     * @param tileIndex The index of the current tile.
     * @param x         The x-coordinate of the tile in the grid.
     * @param y         The y-coordinate of the tile in the grid.
     * @param levelPos  The world position offset of the level.
     * @return null, as the Key is added to the {@link LootManager} and not returned as a standard GameEntity here.
     */
    @Override
    public GameEntity process(int tileIndex, int x, int y, Vector2 levelPos) {
        // We clearly know that this is a KEY, so we use only this type
        lootManager.spawnLoot(levelPos.x + x, levelPos.y + y + 3 * GameConfig.SCALE, LootType.Key);

        return null;
    }

    /**
     * No update for key tiles.
     */
    @Override
    public void update(List<GameEntity> entities, Vector2 levelPos, int x, int y) {
    }

    /**
     * Renders the key tile graphics.
     * Always draws the floor texture first.
     * Then, it checks the {@link LootManager} to see if a Key is still exist.
     * If yes, the pedestal texture is drawn.
     *
     * @param spriteBatch The SpriteBatch used for drawing.
     * @param levelPos    The world position offset of the level.
     * @param x           The x-coordinate of the tile in the grid.
     * @param y           The y-coordinate of the tile in the grid.
     */
    @Override
    public void render(SpriteBatch spriteBatch, Vector2 levelPos, int x, int y) {
        // Be sure to paint the floor, otherwise there will be a black hole under the key
        spriteBatch.draw(floorTexture, levelPos.x + x, levelPos.y + y, 1, 1);

        boolean keyOnPedestal = false;
        for (Loot loot : lootManager.getItems()){
            if (loot instanceof Key){
                keyOnPedestal = true;
            }
        }

        if (keyOnPedestal){
            spriteBatch.draw(pedestalTexture, levelPos.x + x, levelPos.y + y, 1, 1);
        }
    }
}
