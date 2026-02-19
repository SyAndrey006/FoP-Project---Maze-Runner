package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.math.Rectangle;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.map.TileType;
import com.badlogic.gdx.math.Vector2;

/**
 * Performs raycast operations.
 * Determine line-of-sight visibility between entities in the game,
 * checking if walls or obstacles block the view.
 *
 * @author Andrii Synelnyk
 */
public class RaycastUtils {
    /**
     * Checks if there is a clear line of sight between two points.
     * Casts a ray from the start position to the end position using small steps.
     * If the ray encounters a solid tile, it returns false.
     *
     * @param level The current level map.
     * @param start The starting position of the ray.
     * @param end   The ending position of the ray.
     * @return true if the path is clear, has no obstacles, false otherwise.
     */
    public static boolean hasLineOfSight(Level level, Vector2 start, Vector2 end) {
        float distance = start.dst(end);

        Vector2 direction = new Vector2(end).sub(start).nor();

        Vector2 currentPoint = new Vector2(start);

        float stepSize = 0.2f;// Step of checking the view of solid objects
        float traveled = 0;

        while (traveled < distance) {
            int tileX = (int) currentPoint.x;
            int tileY = (int) currentPoint.y;

            if (tileX < 0 || tileY < 0 || tileX >= level.getWidth() || tileY >= level.getHeight()) {
                return false; // We have gone beyond the limits, just think we don't see
            }

            // Check the Tile
            TileType tile = level.getTile(tileX, tileY);
            if (tile != null && tile.isSolid()) {
                return false; // Crashed into the wall, that means we can't see
            }

            currentPoint.mulAdd(direction, stepSize);
            traveled += stepSize;
        }

        // If you went all the way and didn't find the walls
        return true;
    }

    /**
     * Checks if there is a line of sight to any key point of a target hitbox.
     * To ensure accurate detection, this method checks visibility to 5 points on the target hitbox:
     * Center, Top, Bottom, Left, and Right.
     * If any of these points are visible, the target is considered seen.
     *
     * @param level        The current level map.
     * @param enemyCenter  The position of the enemy.
     * @param playerHitbox The hitbox of the player.
     * @return true if any part of the hitbox is visible, false otherwise.
     */
    public static boolean hasLineOfSightToHitbox(Level level, Vector2 enemyCenter, Rectangle playerHitbox) {
        // array of 5 points in of a player hitbox
        Vector2[] points = new Vector2[] {new Vector2(playerHitbox.x + playerHitbox.width * 0.5f,playerHitbox.y + playerHitbox.height * 0.5f), // center
                new Vector2(playerHitbox.x,playerHitbox.y + playerHitbox.height * 0.5f), // left
                new Vector2(playerHitbox.x + playerHitbox.width,playerHitbox.y + playerHitbox.height * 0.5f), // right
                new Vector2(playerHitbox.x + playerHitbox.width * 0.5f,playerHitbox.y + playerHitbox.height), // top
                new Vector2(playerHitbox.x + playerHitbox.width * 0.5f,playerHitbox.y) // bottom
        };

        for (Vector2 p : points) {
            if (hasLineOfSight(level, enemyCenter, p)) {
                return true;
            }
        }
        return false;
    }
}
