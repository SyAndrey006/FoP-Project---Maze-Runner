package de.tum.cit.fop.maze.map.tiles;

import java.util.List;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.map.TileType;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;

/**
 * Manages the rendering and logic for static wall tiles.
 * This manager handles collision indirectly.
 * It selects different wall textures based on the tile located directly below it.
 */
public class WallManager implements TileManager {
    private TextureRegion[] textures;
    private Level level;

    /**
     * Constructs a new WallManager.
     *
     * @param textures An array of wall texture variations.
     * @param level    A reference to the {@link Level} object.
     */
    public WallManager(TextureRegion[] textures, Level level) {
        this.textures = textures;
        this.level = level;
    }

    /**
     * Returns null as wall tiles do not spawn any entities.
     */
    @Override
    public GameEntity process(int tileIndex, int x, int y, Vector2 levelPos) {
        return null;
    }

    /**
     * No update for wall tiles.
     */
    @Override
    public void update(List<GameEntity> entities, Vector2 levelPos, int x, int y) {
    }

    /**
     * Renders the wall texture.
     * Use simple logic to check what tile is below this wall.
     *
     * @param spriteBatch The batch used for drawing.
     * @param levelPos    The world position offset of the map.
     * @param x           The x-coordinate of the tile in the grid.
     * @param y           The y-coordinate of the tile in the grid.
     */
    @Override
    public void render(SpriteBatch spriteBatch, Vector2 levelPos, int x, int y) {
        int textureIndex = 0;
        if (textures.length > 1) { // For floor
            TileType tileBelow = level.getTile(x, y - 1);
            if (tileBelow == null || tileBelow == TileType.Empty) { // Outer wall
                textureIndex = 3;
            }
            else if (tileBelow == TileType.Wall) { // Roof
                textureIndex = 4;
            }
            else { // Normal random (out of 3 textures) wall
                textureIndex = (x % 3 + y % 3) % 3;
            }
        }
        spriteBatch.draw(textures[textureIndex], levelPos.x + x, levelPos.y + y, 1, 1);
    }
}
