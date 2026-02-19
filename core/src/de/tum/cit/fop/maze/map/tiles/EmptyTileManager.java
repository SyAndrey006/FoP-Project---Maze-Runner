package de.tum.cit.fop.maze.map.tiles;

import java.util.List;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;

/**
 * Manages empty space or "void" tiles in the level.
 */
public class EmptyTileManager implements TileManager {
    /**
     * Returns null as empty tiles do not spawn any entities.
     */
    @Override
    public GameEntity process(int tileIndex, int x, int y, Vector2 levelPos) {
        return null;
    }

    /**
     * No update for empty tiles.
     */
    @Override
    public void update(List<GameEntity> entities, Vector2 levelPos, int x, int y) {
    }

    /**
     * No render for empty tiles (invisible).
     */
    @Override
    public void render(SpriteBatch spriteBatch, Vector2 levelPos, int x, int y) {
    }
}
