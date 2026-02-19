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
 * Pushes the player away upon contact.
 * If this trap was hit by a player, it broke.
 * Texture will change to a broken one, and it will take some time to regenerate the trap.
 *
 * @author Andrii Synelnyk
 */
public class BounceTrap extends Trap {
    float pushForce = 20f; // Push 2 tiles

    private TextureRegion brokenTexture; // A texture for a broken trap.

    private float disabledTimer = 0f; // Timer count for trap to go back to normal

    /**
     * Constructs a new Trap entity.
     *
     * @param x             The world x-coordinate.
     * @param y             The world y-coordinate.
     * @param trapTexture   The texture region for the trap itself.
     * @param brokenTexture The texture region for the broken trap.
     */
    public BounceTrap(float x, float y, TextureRegion trapTexture, TextureRegion brokenTexture) {
        super(x, y, TrapType.Bounce, trapTexture, 0.8f);
        this.setTriggerCooldown(0.25f);
        this.brokenTexture = brokenTexture;
    }

    /**
     * Updates the trap's state.
     * Reduces the cooldown and disable timer and checks if the trap should be triggered by the player.
     *
     * @param player The player entity to check against.
     * @param dt The time delta since the last frame.
     */
    @Override
    public void update(Player player, float dt) {
        super.update(player, dt);

        if (disabledTimer > 0) {
            disabledTimer -= dt;
        }
    }

    /**
     * Triggers the bounce effect.
     * Calculates a vector from the trap center to the player center, normalizes it,
     * scales it by the push force, and applies it as an impulse to the player.
     * Plays a bounce sound effect.
     *
     * @param player The player to bounce.
     */
    @Override
    protected void trigger(Player player) {
        if (disabledTimer > 0) return;

        Vector2 trapCenter = new Vector2();
        this.getHitbox().getCenter(trapCenter);

        Vector2 playerCenter = new Vector2();
        player.getHitbox().getCenter(playerCenter);

        Vector2 impulse = playerCenter.sub(trapCenter); // Find a vector to player
        impulse.nor(); // Normalize vector, make bounce power set to 1 Unit scale
        impulse.scl(pushForce); // Amplify strength
        player.applyImpulse(impulse);
        Services.sfxManager.play(SfxId.BOUNCE);
    }

    /**
     * Renders the trap.
     * Draws a "broken" texture if the trap is currently broken, otherwise draws the normal texture.
     *
     * @param spriteBatch The batch used for drawing.
     */
    @Override
    public void render(SpriteBatch spriteBatch) {
        // Draw the trap
        // Change the texture to the broken textures to have visible effect of disabled trap
        if (disabledTimer > 0) {
            spriteBatch.draw(brokenTexture, this.getX(), this.getY(), GameConfig.UNIT_SCALE, GameConfig.UNIT_SCALE);
        }
        else{
            spriteBatch.draw(this.getTrapTexture(), this.getX(), this.getY(), GameConfig.UNIT_SCALE, GameConfig.UNIT_SCALE);
        }
        spriteBatch.setColor(Color.WHITE);

        // Draw a hitbox
        if (this.getShowHitbox()) {
            spriteBatch.setColor(1f, 0f, 0f, 0.5f); // Red
            spriteBatch.draw(this.getHitboxTexture(), this.getHitbox().x, this.getHitbox().y, this.getHitbox().width, this.getHitbox().height); // Draw a square with point and size of hitbox
        }
        spriteBatch.setColor(Color.WHITE);
    }



    public void disableTrap(float duration) {
        disabledTimer = duration;
    }

    public float getDisabledTimer() {
        return disabledTimer;
    }

    public void setDisabledTimer(float disabledTimer) {
        this.disabledTimer = disabledTimer;
    }
}
