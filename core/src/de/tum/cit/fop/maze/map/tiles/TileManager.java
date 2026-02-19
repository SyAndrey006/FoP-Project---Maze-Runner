package de.tum.cit.fop.maze.map.tiles;

import java.util.List;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

import de.tum.cit.fop.maze.map.TileType;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;

public interface TileManager {

    /**
     * This function is meant to be used when implementing tiles which are supposed
     * to spawn something or mutate at the beginning of the game
     * <p>
     * Note that process is only called once, so one tile changing into another and
     * then changing again isn't supported
     * </p>
     * 
     * @param levelPos  The position of the level in the world
     * @param tileIndex The position of the tile in the tile array
     * @return null or the entity that was spawned
     * @author Ben Kirschniak
     */
    public GameEntity process(int tileIndex, int x, int y, Vector2 levelPos);

    /**
     * This function updates the tile at the given position
     *
     * @param entities the list of all entities, so that we can do checking on them
     * @param x        the x position of the tile in the tilegrid
     * @param y        the y position of the tile in the tilegrid
     * @author Ben Kirschniak
     */
    public void update(List<GameEntity> entities, Vector2 levelPos, int x, int y);

    /**
     * This function renders the tile at the given position
     * 
     * @param spriteBatch the sprite batch to render with
     * @param levelPos    the position of the level in the world
     * @param x           the x position of the tile in the tilegrid
     * @param y           the y position of the tile in the tilegrid
     * @author Ben Kirschniak
     */
    public void render(SpriteBatch spriteBatch, Vector2 levelPos, int x, int y);
}
