package de.tum.cit.fop.maze.objects.traps;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Defines the base abstract class for all traps in the game.
 * Handles common logic for all traps.
 * Specific trap effects are implemented in subclasses.
 *
 * @author Andrii Synelnyk
 */
public abstract class Trap{
    private final float x, y; // Coordinates of a trap in a maze
    private final Rectangle hitbox; // Hitbox of a trap, to trigger when player touch it
    private final TrapType type; // Which type of trap is current trap

    private final TextureRegion trapTexture; // Trap texture

    private float triggerTimer = 0; // Timer count for triggering a trap
    private float triggerCooldown; // Time till trap hit next / do an effect on a player

    /*
     * These booleans are used for a console command.
     * If it's true then cheat is used.
     * If it's false then the game is normal.
    */
    private boolean showHitbox = false; // Show hitbox of a trap
    private static Texture hitboxTexture; // It is texture that we use for drawing hitbox of a player



    /**
     * Constructs a new Trap entity.
     * Initializes the trap's position, textures, and creates a collision hitbox.
     *
     * @param x           The world x-coordinate.
     * @param y           The world y-coordinate.
     * @param type        The {@link TrapType} of this trap.
     * @param trapTexture The texture region for the trap itself.
     * @param size        The scaling factor for the hitbox (relative to unit scale).
     */
    public Trap(float x, float y, TrapType type, TextureRegion trapTexture, float size) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.trapTexture = trapTexture;

        this.triggerCooldown = 1.0f; // Default value

        // Create a hitbox that is slightly smaller than the tile (e.g., 80% size)
        // This makes the game feel fairer as pixel-perfect touches won't hurt.
        float trapSize = size * GameConfig.UNIT_SCALE;
        float offset = (GameConfig.UNIT_SCALE - trapSize) / 2;
        this.hitbox = new Rectangle(x + offset, y + offset, trapSize, trapSize);

        Pixmap pixmap; // Used it fow drawing different shapes

        // A white pixel that we use to draw a trap hitbox
        pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        hitboxTexture = new Texture(pixmap);
        pixmap.dispose();
    }


    /**
     * Updates the trap's state.
     * Reduces the cooldown timer and checks if the trap should be triggered by the player.
     *
     * @param player The player entity to check against.
     * @param dt     The time delta since the last frame.
     */
    public void update(Player player, float dt) {
        if (triggerTimer > 0) {
            triggerTimer -= dt;
        }

        if (triggerTimer <= 0 && shouldTrigger(player)) {
            trigger(player);
            triggerTimer = triggerCooldown;
        }
    }

    /**
     * Renders the trap to the screen.
     * Draws trap texture, and if showTextures is on, draws collision hitbox.
     *
     * @param spriteBatch The batch used for drawing.
     */
    public void render(SpriteBatch spriteBatch) {
        // Draw the trap
        spriteBatch.draw(trapTexture, x, y, GameConfig.UNIT_SCALE, GameConfig.UNIT_SCALE);

        // Draw a hitbox
        if (showHitbox) {
            spriteBatch.setColor(1f, 0f, 0f, 0.5f); // Red
            spriteBatch.draw(hitboxTexture, hitbox.x, hitbox.y, hitbox.width, hitbox.height); // Draw a square with point and size of hitbox
        }
        spriteBatch.setColor(Color.WHITE);
    }

    /**
     * Checks if the trap should be triggered by the player.
     * By default, checks if the player's hitbox overlaps with the trap's hitbox.
     * Specific traps like Hole, Inverse and Stun override this logic.
     * Ignores the player if the "ignore" command is active.
     *
     * @param player The player entity.
     * @return true if the trap conditions are met, false otherwise.
     */
    protected boolean shouldTrigger(Player player) {
        // Ignore player when command is on
        if (player.isPlayerIgnored()) {
            return false;
        }

        return this.hitbox.overlaps(player.getHitbox());
    }

    /**
     * Executes the specific effect of the trap.
     * Must be implemented by subclasses.
     *
     * @param player The player entity affected by the trap.
     */
    protected abstract void trigger(Player player);

    // Getters and Setters
    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public TrapType getType() {
        return type;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public TextureRegion getTrapTexture() {
        return trapTexture;
    }

    public float getTriggerTimer() {
        return triggerTimer;
    }

    public Texture getHitboxTexture() {
        return  hitboxTexture;
    }

    public boolean getShowHitbox() {
        return  showHitbox;
    }

    public void setTriggerTimer(float triggerTimer) {
        this.triggerTimer = triggerTimer;
    }

    public void setTriggerCooldown(float triggerCooldown) {
        this.triggerCooldown = triggerCooldown;
    }

    public void setShowHitbox(boolean show) {
        showHitbox = show;
    }
}
