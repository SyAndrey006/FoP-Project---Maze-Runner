package de.tum.cit.fop.maze.objects.loot.lootType;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.Loot;
import de.tum.cit.fop.maze.objects.loot.LootType;
import de.tum.cit.fop.maze.ui.audio.SfxId;
import de.tum.cit.fop.maze.utils.Services;

/**
 * Represents a key item required to unlock next level.
 *
 * @author Andrii Synelnyk
 */
public class Key extends Loot {
    /**
     * Constructs a new Key item.
     *
     * @param x       The x-coordinate in the game world.
     * @param y       The y-coordinate in the game world.
     * @param texture The texture region for rendering the key.
     */
    public Key(float x, float y, TextureRegion texture) {
        super(x, y, LootType.Key, texture);
    }

    /**
     * Adds the key to the player's inventory and plays a sound effect.
     * Checks if the player already has a key to avoid duplicate pickups if applicable.
     *
     * @param player The player collecting the key.
     */
    @Override
    protected void collect(Player player) {
        //Collect key
        if (!player.isHasKey()) {
            player.collectKey();
            System.out.println("Key is collected!");
            Services.sfxManager.play(SfxId.CARD_PICKUP);
        }
    }

}
