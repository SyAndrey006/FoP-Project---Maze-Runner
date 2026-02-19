package de.tum.cit.fop.maze.objects.traps.trapTypes;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.traps.Trap;
import de.tum.cit.fop.maze.objects.traps.TrapType;

/**
 * Instakill player when inside.
 * If the player falls into this trap, a void, it results an instant death.
 *
 * @author Andrii Synelnyk
 */
public class HoleTrap extends Trap {
    /**
     * Constructs a new Trap entity.
     *
     * @param x           The world x-coordinate.
     * @param y           The world y-coordinate.
     * @param trapTexture The texture region for the trap itself.
     */
    public HoleTrap(float x, float y, TextureRegion trapTexture) {
        super(x, y, TrapType.Hole, trapTexture, 1.06f);
    }

    /**
     * Checks if the player should fall into the hole.
     * The trap is only triggered when player hitbox is within the trap's hitbox,
     * ensuring they don't fall in by just touching the edge.
     *
     * @param player The player entity.
     * @return true if the player is fully inside the trap.
     */
    @Override
    protected boolean shouldTrigger(Player player) {
        // Ignore player when command is on
        if (player.isPlayerIgnored()) {
            return false;
        }

        Rectangle trapHitbox = this.getHitbox();
        Rectangle playerHitbox = player.getHitbox();
        return trapHitbox.contains(playerHitbox);
    }

    /**
     * Kills the player instantly.
     * @param player The player falling into the hole.
     */
    @Override
    protected void trigger(Player player) {
        System.out.println("Player fell into the void!");
        player.damage(999); // Instant death
    }
}
