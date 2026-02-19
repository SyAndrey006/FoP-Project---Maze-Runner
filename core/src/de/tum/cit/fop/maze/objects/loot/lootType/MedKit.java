package de.tum.cit.fop.maze.objects.loot.lootType;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.Loot;
import de.tum.cit.fop.maze.objects.loot.LootType;

/**
 * Represents a health restoration item (First Aid Kit).
 * Collecting this item restores a fixed amount of health to the player.
 *
 * @author Andrii Synelnyk
 */
public class MedKit extends Loot {
    private final int addableHeart; // The amount of health points to restore.

    /**
     * Constructs a new MedKit item.
     * By default, this item restores 1 health point.
     *
     * @param x       The x-coordinate in the game world.
     * @param y       The y-coordinate in the game world.
     * @param texture The texture region for rendering the medkit.
     */
    public MedKit(float x, float y, TextureRegion texture) {
        super(x, y, LootType.MedKit, texture);
        addableHeart = 1;
    }

    /**
     * Heals the player by the specified amount.
     * @param player The player collecting the medkit.
     */
    @Override
    protected void collect(Player player) {
        player.heal(addableHeart);
        System.out.println("Heart collected: +1 HP");
    }
}
