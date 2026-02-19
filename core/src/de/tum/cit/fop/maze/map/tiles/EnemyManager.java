package de.tum.cit.fop.maze.map.tiles;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.map.TileType;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.states.DeadState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Create enemy entities when the map is loaded.
 * It also renders the floor and enemy base textures,
 * and applies visual effects to the base once the enemy has been defeated.
 *
 * @author Andrii Synelnyk
 */
public class EnemyManager implements TileManager {
    private final TextureRegion floorTexture; // Textures of a floor under an enemy base
    private final TextureRegion baseTexture; // Textures of enemy base
    private final Map<Integer, Enemy> enemiesOnTiles = new HashMap<>(); // Store to which enemy this tile (base) is
                                                                        // connected
    private Level level;

    /**
     * Constructs a new EnemyManager.
     * Initializes the manager with the textures required for rendering the enemy
     * spawn point, floor
     * and a reference to the current level.
     * 
     * @param floorTexture The texture region used for the floor under the enemy.
     * @param baseTexture  The texture region used for the enemy spawner/base.
     * @param level        The current level instance.
     */
    public EnemyManager(TextureRegion floorTexture, TextureRegion baseTexture, Level level) {
        this.floorTexture = floorTexture;
        this.baseTexture = baseTexture;
        this.level = level;
    }

    /**
     * Processes a tile to spawn an enemy entity.
     * Creates a new {@link Enemy} at calculated world position and added to a
     * HashMap with index.
     * 
     * @param tileIndex The position of the tile in the tile array.
     * @param x         The x-coordinate of the tile in the grid.
     * @param y         The y-coordinate of the tile in the grid.
     * @param levelPos  The world position offset of the map.
     * @return The created {@link Enemy} entity.
     */
    @Override
    public GameEntity process(int tileIndex, int x, int y, Vector2 levelPos) {
        Enemy enemy = new Enemy(levelPos.x + x, levelPos.y + y);
        enemiesOnTiles.put(tileIndex, enemy);
        return enemy;
    }

    /**
     * No update for enemy tiles.
     */
    @Override
    public void update(List<GameEntity> entities, Vector2 levelPos, int x, int y) {
    }

    /**
     * Renders the tile graphics associated with the enemy spawner.
     * Draws the floor texture and the base texture.
     * If the enemy associated with this tile is currently dead (in
     * {@link DeadState}), draws  and starts
     * flashing when he will soon respawn.
     * 
     * @param spriteBatch The batch used for drawing.
     * @param levelPos    The world position offset of the map.
     * @param x           The x-coordinate of the tile in the grid.
     * @param y           The y-coordinate of the tile in the grid.
     */
    @Override
    public void render(SpriteBatch spriteBatch, Vector2 levelPos, int x, int y) {
        // draw a floor under an enemy so there won't be a hole
        spriteBatch.draw(floorTexture, levelPos.x + x, levelPos.y + y, 1, 1);

        int width = level.getWidth();
        int index = y * width + x;

        Enemy enemy = enemiesOnTiles.get(index);

        if (enemy != null && enemy.getCurrentState() instanceof DeadState) {
            float timeLeft = enemy.getTimer();

            boolean flash = (timeLeft < 1.0f) && ((timeLeft * 10) % 3 > 1);
            if (!flash) {
                spriteBatch.setColor(0.7f, 0.7f, 0.7f, 1.0f);
            }
        }

        spriteBatch.draw(baseTexture, levelPos.x + x, levelPos.y + y, 1, 1);
        spriteBatch.setColor(Color.WHITE);
    }
}
