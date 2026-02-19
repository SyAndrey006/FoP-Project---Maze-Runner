package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.map.TileType;

public final class TileCollider {
    private final Rectangle tileRect = new Rectangle();

    /**
     * Resolves collisions for an AABB against solid tiles using per-axis clamping.
     * The {@code step} vector is a per-frame displacement in world units (already
     * scaled by dt).
     * On collision, the colliding component of {@code step} is set to zero.
     *
     * @param level  tile map accessor
     * @param hitbox entity hitbox in world coordinates (modified)
     * @param pos    entity origin position, kept in sync with hitbox correction
     *               (modified)
     * @param step   per-frame displacement (modified on collision)
     */
    public void resolve(Level level, Rectangle hitbox, Vector2 pos, Vector2 step) {
        final float ts = GameConfig.UNIT_SCALE;
        final float EPS = ts * 0.0001f;

        if (step.x != 0f) {
            float dx = step.x;
            float newX = hitbox.x + dx;

            int minY = (int) Math.floor((hitbox.y + EPS) / ts);
            int maxY = (int) Math.floor((hitbox.y + hitbox.height - EPS) / ts);

            boolean hit = false;

            if (dx > 0f) {
                float rightEdge = newX + hitbox.width;
                int tx = (int) Math.floor((rightEdge - EPS) / ts);

                float bestX = newX;
                for (int ty = minY; ty <= maxY; ty++) {
                    TileType tile = level.getTile(tx, ty);
                    if (tile == null || !tile.isSolid())
                        continue;

                    float tileLeft = tx * ts;
                    if (rightEdge > tileLeft + EPS) {
                        float candidate = tileLeft - hitbox.width;
                        if (!hit || candidate < bestX)
                            bestX = candidate;
                        hit = true;
                    }
                }

                if (hit) {
                    newX = bestX;
                    step.x = 0f;
                }
            } else {
                float leftEdge = newX;
                int tx = (int) Math.floor((leftEdge + EPS) / ts);

                float bestX = newX;
                for (int ty = minY; ty <= maxY; ty++) {
                    TileType tile = level.getTile(tx, ty);
                    if (tile == null || !tile.isSolid())
                        continue;

                    float tileRight = (tx + 1) * ts;
                    if (leftEdge < tileRight - EPS) {
                        float candidate = tileRight;
                        if (!hit || candidate > bestX)
                            bestX = candidate;
                        hit = true;
                    }
                }

                if (hit) {
                    newX = bestX;
                    step.x = 0f;
                }
            }

            float applied = newX - hitbox.x;
            hitbox.x = newX;
            pos.x += applied;
        }

        if (step.y != 0f) {
            float dy = step.y;
            float newY = hitbox.y + dy;

            int minX = (int) Math.floor((hitbox.x + EPS) / ts);
            int maxX = (int) Math.floor((hitbox.x + hitbox.width - EPS) / ts);

            boolean hit = false;

            if (dy > 0f) {
                float topEdge = newY + hitbox.height;
                int ty = (int) Math.floor((topEdge - EPS) / ts);

                float bestY = newY;
                for (int tx = minX; tx <= maxX; tx++) {
                    TileType tile = level.getTile(tx, ty);
                    if (tile == null || !tile.isSolid())
                        continue;

                    float tileBottom = ty * ts;
                    if (topEdge > tileBottom + EPS) {
                        float candidate = tileBottom - hitbox.height;
                        if (!hit || candidate < bestY)
                            bestY = candidate;
                        hit = true;
                    }
                }

                if (hit) {
                    newY = bestY;
                    step.y = 0f;
                }
            } else {
                float bottomEdge = newY;
                int ty = (int) Math.floor((bottomEdge + EPS) / ts);

                float bestY = newY;
                for (int tx = minX; tx <= maxX; tx++) {
                    TileType tile = level.getTile(tx, ty);
                    if (tile == null || !tile.isSolid())
                        continue;

                    float tileTop = (ty + 1) * ts;
                    if (bottomEdge < tileTop - EPS) {
                        float candidate = tileTop;
                        if (!hit || candidate > bestY)
                            bestY = candidate;
                        hit = true;
                    }
                }

                if (hit) {
                    newY = bestY;
                    step.y = 0f;
                }
            }

            float applied = newY - hitbox.y;
            hitbox.y = newY;
            pos.y += applied;
        }
    }
}
