package de.tum.cit.fop.maze.objects.loot.lootType;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.Loot;
import de.tum.cit.fop.maze.objects.loot.LootType;

/**
 * Represents an experience item dropped by enemies.
 * Collecting experience allows player to level up and evolute himself via skill tree.
 *
 * @author Andrii Synelnyk
 */
public class Exp extends Loot {
    private int amountOfExp; // Amount of experience points this orb provides

    /**
     * Constructs an Exp orb with a default value of 10 EXP.
     *
     * @param x       The x-coordinate in the game world.
     * @param y       The y-coordinate in the game world.
     * @param texture The texture region for rendering the orb.
     */
    public Exp(float x, float y, TextureRegion texture) {
        super(x, y, LootType.Exp, texture);
        this.amountOfExp = 10;
    }

    /**
     * Constructs an Exp orb with a specific value.
     * Used for loading a loot from save file.
     *
     * @param x           The x-coordinate in the game world.
     * @param y           The y-coordinate in the game world.
     * @param texture     The texture region for rendering the orb.
     * @param amountOfExp The amount of experience points this orb contains.
     */
    public Exp(float x, float y, TextureRegion texture, int amountOfExp) {
        super(x, y, LootType.Exp, texture);
        this.amountOfExp = amountOfExp;
    }

    /**
     * Adds the experience points to the player's stats.
     * @param player The player collecting the experience orb.
     */
    @Override
    protected void collect(Player player) {
        player.addExp(amountOfExp);
        System.out.println("Exp collected: +" + amountOfExp);
    }

    public int getAmount() {
        return amountOfExp;
    }
}
