package de.tum.cit.fop.maze.map.tiles;

import java.util.List;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;

/**
 * Manages the starting point of the level.
 * This class renders the entry point texture and is responsible for spawning the
 * {@link Player} entity at the correct coordinates when the level is loaded.
 */
public class EntryPointManager implements TileManager {
    private TextureRegion textureRegion;

    /**
     * Constructs a new EntryPointManager.
     * @param textureRegion The texture region used for the starting under the player.
     */
    public EntryPointManager(TextureRegion textureRegion) {
        this.textureRegion = textureRegion;
    }

    /**
     * Spawns the Player entity at this tile's position.
     * * @param index    The tile index.
     * @param x        The x-coordinate in the grid.
     * @param y        The y-coordinate in the grid.
     * @param levelPos The world position offset.
     * @return A new {@link Player} instance positioned at this tile.
     */
    @Override
    public GameEntity process(int index, int x, int y, Vector2 levelPos) {
        return new Player(levelPos.x + x, levelPos.y + y);
    }

    /**
     * No update for entry point tiles.
     */
	@Override
	public void update(List<GameEntity> entities, Vector2 levelPos, int x, int y) {
	}

    /**
     * Renders the entry point texture.
     */
	@Override
	public void render(SpriteBatch spriteBatch, Vector2 levelPos, int x, int y) {
        spriteBatch.draw(textureRegion, levelPos.x + x, levelPos.y + y, 1, 1);
	}
}
