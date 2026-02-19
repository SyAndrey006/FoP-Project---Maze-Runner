package de.tum.cit.fop.maze.objects.loot.lootType;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.Loot;
import de.tum.cit.fop.maze.objects.loot.LootType;

/**
 * Represents a power-up item that grants temporary protection.
 * When collected, it activates a shield on the player for a set duration.
 *
 * @author Andrii Synelnyk
 */
public class ShieldGenerator extends Loot {
    private final float duration; // The duration of the shield effect.

    /**
     * Constructs a new ShieldGenerator item.
     * The default duration is set to 10.0 seconds.
     *
     * @param x       The x-coordinate in the game world.
     * @param y       The y-coordinate in the game world.
     * @param texture The texture region for rendering the shield generator.
     */
    public ShieldGenerator(float x, float y, TextureRegion texture) {
        super(x, y, LootType.ShieldGenerator, texture);
        this.duration = 10.0f; // AKA 10 seconds
    }

    /**
     * Activates the shield effect on the player for the set duration.
     * @param player The player collecting the shield generator.
     */
    @Override
    protected void collect(Player player) {
        player.shield(duration);
        System.out.println("Shield activated for " + duration + "s!");
    }
}
