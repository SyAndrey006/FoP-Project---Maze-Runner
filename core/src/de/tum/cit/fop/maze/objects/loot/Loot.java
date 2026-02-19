package de.tum.cit.fop.maze.objects.loot;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Represents a collectible item (loot) in the game world.
 * Handles the common properties of all loot.
 *
 * @author Andrii Synelnyk
 */
public abstract class Loot {
    private final float x, y; // Coordinates of loot in maze
    private final Rectangle hitbox; // Hitbox for a loot
    private final LootType type; // Which type of loot is current item

    private final TextureRegion lootTexture; // Texture of a loot

    private boolean markedForRemoval = false; // Trigger for loot removal after we pick it up

    /*
     * These booleans are used for a console command.
     * If it's true then cheat is used.
     * If it's false then the game is normal.
   */
    private boolean showHitbox = false; // Show hitbox of a player
    private static Texture hitboxTexture; // It is texture that we use for drawing hitbox of loot

    /**
     * Constructs a new Loot item.
     * Initializes the position, type, texture, and creates a collision hitbox centered on the item.
     * Also prepares the hitbox texture for hitbox visualization.
     *
     * @param x           The x-coordinate in the game world.
     * @param y           The y-coordinate in the game world.
     * @param type        The type of loot (e.g., Coin, MedKit).
     * @param lootTexture The texture region to render for this item.
     */
    public Loot(float x, float y, LootType type, TextureRegion lootTexture) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.lootTexture = lootTexture;

        float offset = (GameConfig.UNIT_SCALE - GameConfig.LOOT_SCALE) / 2;
        this.hitbox = new Rectangle(x + offset, y + offset, GameConfig.LOOT_SCALE, GameConfig.LOOT_SCALE);

        Pixmap pixmap; // Used it fow drawing different shapes

        // A white pixel that we use to draw a player hitbox
        pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        hitboxTexture = new Texture(pixmap);
        pixmap.dispose();
    }

    /**
     * Updates the loot logic.
     * Checks for collisions with the player.
     * If the player's hitbox overlaps with this item, the {@link #collect(Player)} method is triggered, and the item is marked for removal.
     *
     * @param player The player entity to check for collisions.
     */
    public void update(Player player) {
        if (markedForRemoval) return;

        if (this.hitbox.overlaps(player.getHitbox())) {
            collect(player);
            markedForRemoval = true;
        }
    }

    /**
     * Renders the loot at the screen.
     * Draws the loot texture at its position.
     * If the showHitbox is on, it also draws red collision hitbox.
     *
     * @param spriteBatch The batch used for drawing.
     */
    public void render(SpriteBatch spriteBatch) {
        float offset = (GameConfig.UNIT_SCALE - GameConfig.LOOT_SCALE) / 2;
        spriteBatch.draw(lootTexture, x + offset, y + offset, GameConfig.LOOT_SCALE, GameConfig.LOOT_SCALE);

        // Draw a hitbox
        if (showHitbox) {
            spriteBatch.setColor(1f, 0f, 0f, 0.5f); // Red
            spriteBatch.draw(hitboxTexture, hitbox.x, hitbox.y, hitbox.width, hitbox.height); // Draw a square with point and size of hitbox
        }
        spriteBatch.setColor(Color.WHITE);
    }

    /**
     * Defines the effect of collecting this item.
     * This method is implemented by subclasses.
     *
     * @param player The player who collected the item.
     */
    protected abstract void collect(Player player);

    // Getters and Setters
    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public LootType getType() {
        return type;
    }

    public boolean isShowHitbox() {
        return showHitbox;
    }

    public boolean isMarkedForRemoval() {
        return markedForRemoval;
    }

    public void setShowHitbox(boolean showHitbox) {
        this.showHitbox = showHitbox;
    }
}
