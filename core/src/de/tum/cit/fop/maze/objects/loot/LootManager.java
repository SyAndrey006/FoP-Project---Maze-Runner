package de.tum.cit.fop.maze.objects.loot;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.lootType.*;
import de.tum.cit.fop.maze.utils.GameConfig;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Manages all loot in the game.
 * Stores items in a list, load textures for them, update their state and render them.
 *
 * @author Andrii Synelnyk
 */
public class LootManager {
    private List<Loot> items; // A list of all loot thar ir currently on a floor
    private TextureRegion[][] lootSprites; // A big texture sheet for a loot, from which we choose.

    /*
      These booleans are used for a console command.
      If it's true then cheat is used.
      If it's false then the game is normal.
   */
    private boolean showHitbox = false; // Show hitbox of a player

    /**
     * Constructs a new LootManager with an empty list of items.
     */
    public LootManager() {
        this.items = new ArrayList<>();
    }

    /**
     * Loads the loot sprite sheet from the asset manager and splits it into individual textures.
     * @param assetManager The asset manager to retrieve the texture file.
     */
    public void loadAssets(AssetManager assetManager) {
        Texture lootTexture = assetManager.get(GameConfig.FILE_LOOT, Texture.class);

        if (lootTexture != null) {
            this.lootSprites = TextureRegion.split(lootTexture, 16, 16);
        }
    }

    /**
     * Spawns a loot item of a specific type at the given coordinates.
     *
     * @param x    The x-coordinate to spawn the item.
     * @param y    The y-coordinate to spawn the item.
     * @param type The {@link LootType} of the item to spawn.
     */
    public void spawnLoot(float x, float y, LootType type) {
        if (lootSprites == null) return;

        TextureRegion texture = getTextureForType(type);
        Loot newItem = null;

        switch (type) {
            case MedKit -> newItem = new MedKit(x, y, texture);
            case EnergyDrink -> newItem = new EnergyDrink(x, y, texture);
            case ShieldGenerator -> newItem = new ShieldGenerator(x, y, texture);
            case Coin -> newItem = new Coin(x, y, texture);
            case Exp -> newItem = new Exp(x, y, texture);
            case Key -> newItem = new Key(x, y, texture);
            default -> newItem = new Coin(x, y, texture);
        }

        if (newItem != null) {
            newItem.setShowHitbox(showHitbox);
            this.items.add(newItem);
        }
    }

    /**
     * Spawns a loot item of a specific type at the given coordinates, but with specific value for coins and experience.
     * The rest use default values, defined in subclasses.
     *
     * @param x      The x-coordinate to spawn the item.
     * @param y      The y-coordinate to spawn the item.
     * @param type   The {@link LootType} of the item to spawn.
     * @param amount The specific amount for the item.
     */
    public void spawnLoot(float x, float y, LootType type, int amount) {
        if (lootSprites == null) return;

        TextureRegion texture = getTextureForType(type);
        Loot newItem = null;

        switch (type) {
            case MedKit -> newItem = new MedKit(x, y, texture);
            case EnergyDrink -> newItem = new EnergyDrink(x, y, texture);
            case ShieldGenerator -> newItem = new ShieldGenerator(x, y, texture);
            case Coin -> newItem = new Coin(x, y, texture, amount);
            case Exp -> newItem = new Exp(x, y, texture, amount);
            case Key -> newItem = new Key(x, y, texture);
            default -> newItem = new Coin(x, y, texture);
        }

        if (newItem != null) {
            newItem.setShowHitbox(showHitbox);
            this.items.add(newItem);
        }
    }

    /**
     * Return the correct texture region from the sprite sheet based on the loot type.
     *
     * @param type The loot type.
     * @return The {@link TextureRegion} corresponding to the type.
     */
    private TextureRegion getTextureForType(LootType type) {
        switch (type) {
            case MedKit: return lootSprites[0][0];
            case EnergyDrink: return lootSprites[0][2];
            case ShieldGenerator: return lootSprites[1][1];
            case Coin: return lootSprites[0][1];
            case Exp: return lootSprites[0][3];
            case Key: return lootSprites[1][0];
            default: return lootSprites[0][1];
        }
    }

    /**
     * Updates all active loot items.
     * It calls update method for each item.
     * Removes items that have been marked for removal.
     *
     * @param player The player entity.
     */
    public void update(Player player) {
        Iterator<Loot> iter = items.iterator();
        while (iter.hasNext()) {
            Loot item = iter.next();
            item.update(player);
            if (item.isMarkedForRemoval()) {
                iter.remove();
            }
        }
    }

    /**
     * Renders all active loot using the provided sprite batch.
     * @param batch The sprite batch to draw with.
     */
    public void render(SpriteBatch batch) {
        for (Loot item : items) {
            item.render(batch);
        }
    }

    public List<Loot> getItems() {
        return items;
    }

    /**
     * Toggles the debug hitbox visualization for all current and future loot items.
     * @param show true to show hitboxes, false to hide them.
     */
    public void setLootShowHitbox(boolean show) {
        showHitbox = show;
        for (Loot item : items) {
            item.setShowHitbox(showHitbox);
        }
    }
}
