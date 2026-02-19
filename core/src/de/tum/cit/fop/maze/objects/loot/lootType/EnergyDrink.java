package de.tum.cit.fop.maze.objects.loot.lootType;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.Loot;
import de.tum.cit.fop.maze.objects.loot.LootType;

/**
 * Represents a consumable item that restores the player's stamina to maximal value,
 * allowing for more sprinting.
 *
 * @author Andrii Synelnyk
 */
public class EnergyDrink extends Loot {
    /**
     * Constructs a new EnergyDrink item.
     *
     * @param x       The x-coordinate in the game world.
     * @param y       The y-coordinate in the game world.
     * @param texture The texture region for rendering the energy drink.
     */
    public EnergyDrink(float x, float y, TextureRegion texture) {
        super(x, y, LootType.EnergyDrink, texture);
    }

    /**
     * Triggers the stamina regeneration effect on the player.
     * @param player The player collecting the energy drink.
     */
    @Override
    protected void collect(Player player) {
        player.regainStamina();
        System.out.println("Stamina regained!");
    }

}
