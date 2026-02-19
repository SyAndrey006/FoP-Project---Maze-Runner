package de.tum.cit.fop.maze.save.helpers;

import de.tum.cit.fop.maze.objects.loot.Loot;
import de.tum.cit.fop.maze.objects.loot.lootType.*;

/**
 * Save {@link Loot} objects.
 * Stores all useful information about the loot.
 *
 * @author Andrii Synelnyk
 */
public class LootSaveData {
    public float x, y;
    public String type;
    public int amount;

    private boolean showHitbox;

    /**
     * Default constructor.
     */
    public LootSaveData() {}

    /**
     * Creates an LootSaveData instance from an existing loot.
     * Special handling for {@link Coin} and {@link Exp} types to save their specific amounts.
     *
     * @param loot The loot item to save.
     * @return The populated data object.
     */
    public static LootSaveData saveFrom(Loot loot) {
        LootSaveData data = new LootSaveData();

        data.x = loot.getX();
        data.y = loot.getY();

        data.type = loot.getType().name();

        if (loot instanceof Coin coin) {
            data.amount = coin.getAmount();
        }
        else if (loot instanceof Exp exp) {
            data.amount = exp.getAmount();
        }

        data.showHitbox = loot.isShowHitbox();

        return data;
    }
}
