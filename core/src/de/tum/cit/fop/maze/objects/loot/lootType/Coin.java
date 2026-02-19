package de.tum.cit.fop.maze.objects.loot.lootType;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.Loot;
import de.tum.cit.fop.maze.objects.loot.LootType;

/**
 * Represents a currency item in the game.
 * Coins can be collected by the player and could be spent in a shop.
 * The amount of gold provided can be fixed or randomized.
 *
 * @author Andrii Synelnyk
 */
public class Coin extends Loot {
    private int amountOfCoins; // Value of collected coin

    /**
     * Constructs a Coin with a random value (10,20,30,40,50)
     *
     * @param x       The x-coordinate in the game world.
     * @param y       The y-coordinate in the game world.
     * @param texture The texture region for rendering the coin.
     */
    public Coin(float x, float y, TextureRegion texture) {
        super(x, y, LootType.Coin, texture);
        this.amountOfCoins = MathUtils.random(1, 5) * 10;
    }

    /**
     * Constructs a Coin with a specific value.
     * Used for loading a loot from save file.
     *
     * @param x             The x-coordinate in the game world.
     * @param y             The y-coordinate in the game world.
     * @param texture       The texture region for rendering the coin.
     * @param amountOfCoins The specific monetary value of this coin.
     */
    public Coin(float x, float y, TextureRegion texture, int amountOfCoins) {
        super(x, y, LootType.Coin, texture);
        this.amountOfCoins = amountOfCoins;
    }

    /**
     * Increase player's current wealth.
     * @param player The player collecting the coin.
     */
    @Override
    protected void collect(Player player) {
        player.addCoins(amountOfCoins);
        System.out.println("Coin collected: +"  + amountOfCoins + " Gold");
    }

    public int getAmount() {
        return amountOfCoins;
    }
}
