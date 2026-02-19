package de.tum.cit.fop.maze.objects.traps.trapTypes;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.traps.Trap;
import de.tum.cit.fop.maze.objects.traps.TrapType;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Extends from the floor and damage player.
 * Deals direct damage to the player when stepped on.
 * Visually changing between a hidden state and an active state.
 *
 * @author Andrii Synelnyk
 */
public class SpikeTrap extends Trap {
    private TextureRegion hiddenTexture; //Trap texture when it's hidden

    private float activeTimer = 0.0f; // Timer to control the visual display of active spikes.

    /**
     * Constructs a new Trap entity.
     *
     * @param x             The world x-coordinate.
     * @param y             The world y-coordinate.
     * @param trapTexture   The texture region for the trap itself.
     * @param hiddenTexture The texture region for the hidden trap.
     */
    public SpikeTrap(float x, float y, TextureRegion trapTexture,  TextureRegion hiddenTexture) {
        super(x, y, TrapType.Spike, trapTexture, 0.8f);
        this.hiddenTexture = hiddenTexture;
    }

    /**
     * Updates the trap's state.
     * Reduces the cooldown and activeTimer timer and checks if the trap should be triggered by the player.
     *
     * @param player The player entity to check against.
     * @param dt     The time delta since the last frame.
     */
    @Override
    public void update(Player player, float dt) {
        super.update(player, dt);

        if(activeTimer > 0) {
            activeTimer -= dt;
        }

    }

    /**
     * Damages the player and sets visual effect timer.
     * @param player The player to damage.
     */
    @Override
    protected void trigger(Player player) {
        player.damage(1);
        activeTimer = 0.3f;
        System.out.println("Spike hit!");
    }

    /**
     * Renders the trap.
     * Displays the trap texture if it's active, otherwise displays the hidden texture.
     *
     * @param spriteBatch The batch used for drawing.
     */
    @Override
    public void render(SpriteBatch spriteBatch) {
        // Draw the trap
        if (activeTimer > 0) {
            spriteBatch.draw(this.getTrapTexture(), this.getX(), this.getY(), GameConfig.UNIT_SCALE, GameConfig.UNIT_SCALE);
        }
        else{
            spriteBatch.draw(hiddenTexture, this.getX(), this.getY(), GameConfig.UNIT_SCALE, GameConfig.UNIT_SCALE);
        }
        spriteBatch.setColor(Color.WHITE);

        // Draw a hitbox
        if (this.getShowHitbox()) {
            spriteBatch.setColor(1f, 0f, 0f, 0.5f); // Red
            spriteBatch.draw(this.getHitboxTexture(), this.getHitbox().x, this.getHitbox().y, this.getHitbox().width, this.getHitbox().height); // Draw a square with point and size of hitbox
        }
        spriteBatch.setColor(Color.WHITE);
    }

    public float getActiveTimer() {
        return activeTimer;
    }

    public void setActiveTimer(float activeTimer) {
        this.activeTimer = activeTimer;
    }
}
