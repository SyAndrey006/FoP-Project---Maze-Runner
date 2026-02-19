package de.tum.cit.fop.maze.objects.traps.trapTypes;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.traps.Trap;
import de.tum.cit.fop.maze.objects.traps.TrapType;
import de.tum.cit.fop.maze.ui.audio.SfxId;
import de.tum.cit.fop.maze.utils.GameConfig;
import de.tum.cit.fop.maze.utils.Services;

/**
 * Inverts the player's movement controls when stepped.
 * When triggered, Up becomes Down, Left becomes Right ... , for a short period of time.
 *
 * @author Andrii Synelnyk
 */
public class InverseTrap extends Trap {
    /**
     * Constructs a new Trap entity.
     *
     * @param x          The world x-coordinate.
     * @param y          The world y-coordinate.
     * @param trapTexture The texture region for the trap itself.
     */
    public InverseTrap(float x, float y, TextureRegion trapTexture) {
        super(x, y, TrapType.Inverse, trapTexture, 0.8f);
        this.setTriggerCooldown(10.0f);
    }

    /**
     * Checks if the trap should trigger.
     * Uses a distance-based check (center to center < x units) instead of simple overlap.
     *
     * @param player The player entity.
     * @return true if the player is close enough to the center.
     */
    @Override
    protected boolean shouldTrigger(Player player) {
        // Ignore player when command is on
        if (player.isPlayerIgnored()) {
            return false;
        }

        Vector2 trapCenter = new Vector2();
        this.getHitbox().getCenter(trapCenter);

        Vector2 playerCenter = new Vector2();
        player.getHitbox().getCenter(playerCenter);

        return trapCenter.dst(playerCenter) < 0.5f;
    }

    /**
     * Inverts the player's controls for set time.
     * @param player The player to invert.
     */
    @Override
    protected void trigger(Player player) {
        System.out.println("Controls inverted!");
        Services.sfxManager.play(SfxId.GRAVITY);
        player.invert(5.0f); // 5 seconds of inversion
    }

    /**
     * Renders the trap.
     * It draws trap gray when trap is on cooldown.
     *
     * @param spriteBatch The batch used for drawing.
     */
    @Override
    public void render(SpriteBatch spriteBatch) {
        // Change color to darker to have visible effect of a trap on cooldown
        if (this.getTriggerTimer() > 0) {
            spriteBatch.setColor(0.7f, 0.7f, 0.7f, 1.0f);
        }
        // Draw the trap
        spriteBatch.draw(this.getTrapTexture(), this.getX(), this.getY(), GameConfig.UNIT_SCALE, GameConfig.UNIT_SCALE);
        spriteBatch.setColor(Color.WHITE);

        // Draw a hitbox
        if (this.getShowHitbox()) {
            spriteBatch.setColor(1f, 0f, 0f, 0.5f); // Red
            spriteBatch.draw(this.getHitboxTexture(), this.getHitbox().x, this.getHitbox().y, this.getHitbox().width, this.getHitbox().height); // Draw a square with point and size of hitbox
        }
        spriteBatch.setColor(Color.WHITE);
    }
}
