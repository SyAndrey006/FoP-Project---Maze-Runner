package de.tum.cit.fop.maze.map.tiles;

import java.util.List;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import de.tum.cit.fop.maze.map.TileType;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.lootType.Key;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Manages the level exit tile.
 * This manager handles the logic for finishing the level.
 * It checks if the player has collected the required {@link Key}, updates the exit's visual state,
 * and triggers the level completion flag when the player steps on the activated exit.
 */
public class ExitManager implements TileManager {
    private TextureRegion notActivatedtextureRegion;
    private TextureRegion activatedTextureRegion;
    private boolean activated = false;

    private final static float ExitDim = 0.8f * GameConfig.UNIT_SCALE;

    /**
     * Constructs a new ExitManager with textures for both states.
     *
     * @param notActivatedtextureRegion The texture to display when the exit is locked (Player has no key).
     * @param activatedTextureRegion    The texture to display when the exit is unlocked (Player has a key).
     */
    public ExitManager(TextureRegion notActivatedtextureRegion, TextureRegion activatedTextureRegion) {
        this.notActivatedtextureRegion = notActivatedtextureRegion;
        this.activatedTextureRegion = activatedTextureRegion;
    }

    /**
     * Returns null as exit tiles do not spawn any entities.
     */
    @Override
    public GameEntity process(int index, int x, int y, Vector2 levelPos) {
        return null;
    }


    /**
     * Updates the exit state logic.
     * Scans for the {@link Player} entity to check if they possess the key.
     * If the key is found, the exit becomes activated and the level is marked as done.
     *
     * @param entities List of active game entities.
     * @param levelPos World position offset.
     * @param x        Tile x-coordinate.
     * @param y        Tile y-coordinate.
     */
	@Override
	public void update(List<GameEntity> entities, Vector2 levelPos, int x, int y) {
        for (int i = 0; i < entities.size(); i++) {
            var entity = entities.get(i);
            // changed to continue until we find a player
            if (!(entity instanceof Player)) {
                continue;
            }
            Player player = (Player)entity;
            activated = player.isHasKey();

            var playerHitbox = player.getHitbox();
            float offset = (GameConfig.UNIT_SCALE) / 2 - (ExitDim / 2);
            Rectangle exitHitbox = new Rectangle(levelPos.x + x + offset,
                    levelPos.y + y + offset, ExitDim, ExitDim);

            Vector2 trapCenter = new Vector2();
            exitHitbox.getCenter(trapCenter);

            Vector2 playerCenter = new Vector2();
            playerHitbox.getCenter(playerCenter);

            Vector2 impulse = playerCenter.sub(trapCenter);
            if (playerHitbox.overlaps(exitHitbox) && player.isHasKey()) {
                player.setLevelDone(true);
            }

        }
	}

    /**
     * Renders the exit texture based on its state.
     * Draws the activated texture if the player has the key, otherwise draws not activated texture.
     */
	@Override
	public void render(SpriteBatch spriteBatch, Vector2 levelPos, int x, int y) {
        if (!activated) {
            spriteBatch.draw(notActivatedtextureRegion, levelPos.x + x, levelPos.y + y, 1, 1);
        }
        else{
            spriteBatch.draw(activatedTextureRegion, levelPos.x + x, levelPos.y + y, 1, 1);

        }
	}
}
