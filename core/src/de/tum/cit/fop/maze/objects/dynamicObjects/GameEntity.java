package de.tum.cit.fop.maze.objects.dynamicObjects;

import java.util.List;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

import de.tum.cit.fop.maze.map.Level;

public interface GameEntity {
    /**
     * This function takes a list of all entities for purposes of
     * checking against them.
     * <p>
     * Should checking against other entities not be necessary,
     * simply don't use the entities list to save computation time
     * </p>
     * 
     * @param entities The list of all entities
     * @param level    A reference to the level
     * @param dt       The time between this update and last update
     * @author Ben Kirschniak
     */
    public void update(List<GameEntity> entities, final Level level, float dt);

    /**
     * This function should contain all the rendering logic for
     * the entity and do all error handling internally
     * 
     * @param spriteBatch
     * @param dt          The time between this update and last update
     * @author Ben Kirschniak
     */
    public void render(SpriteBatch spriteBatch, float dt);

    /**
     * This function is used to retrieve the hitbox of other entities to be able to
     * do collision checks on them
     * 
     * @return the Hitbox of the entity or null if it doesn't have any. The case
     *         that null is returned should always be handled
     * @author Ben Kirschniak
     */
    public Rectangle getHitbox();

    /**
     * This function is used to load assets the entity might need using the
     * assetLoader
     * 
     * @author Ben Kirschniak
     */
    public void loadAssets(AssetManager assetManager);
}
