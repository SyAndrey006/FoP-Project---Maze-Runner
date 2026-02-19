package de.tum.cit.fop.maze.ui.audio;

import com.badlogic.gdx.math.Vector2;

/**
 * Responsible for controlling footstep sounds.
 * When the player is travelling through the map, plays step sounds randomly according to the distance travelled.
 * Safeguards exist for edge cases.
 */
public class FootstepController {
    private final SFXManager sfx;
    private final SfxId[] steps = {SfxId.FOOTSTEP_0, SfxId.FOOTSTEP_1, SfxId.FOOTSTEP_2, SfxId.FOOTSTEP_3, SfxId.FOOTSTEP_4};

    private final Vector2 lastPos = new Vector2();
    private boolean hasLast = false;
    private float distAcc = 0f;

    private float stepDistance = 0.67f;
    private float volume = 1f;

    public FootstepController(SFXManager sfx){
        this.sfx = sfx;
    }

    /**
     * Resets accumulated distance to avoid bugs.
     *
     * @param playerPos is the current position of the player.
     */
    public void reset(Vector2 playerPos) {
        lastPos.set(playerPos);
        hasLast = true;
        distAcc = 0f;
    }

    /**
     * Initializes player's last position.
     * Calculates the distance the player has covered since the previous update call.
     * The distance gets accumulated in {@code distAcc}.
     * When the accumulated distance exceeds {@code stepDistance}, plays a random footstep sound (with slight pitch variation).
     * Includes safeguards for the first valid update (no previous position), unrealistically large distance covered by the player.
     *
     * @param playerPos is the current position of the player.
     * @param canPlay is a flag determining if the sound can be played.
     */
    public void update(Vector2 playerPos, boolean canPlay){
        if(!canPlay){
            hasLast = false;
            distAcc = 0f;
            return;
        }

        if(!hasLast){
            lastPos.set(playerPos);
            hasLast = true;
            return;
        }

        float dx = playerPos.x - lastPos.x;
        float dy = playerPos.y - lastPos.y;
        float moved = (float) Math.sqrt(dx*dx+dy*dy);


        // if movement is unrealistically large, treat it as a reset
        float teleportThreshold = Math.max(stepDistance * 8f, 2f);
        if (moved > teleportThreshold) {
            reset(playerPos);
            return;
        }

        lastPos.set(playerPos);
        if (moved < 0.001f) return;

        distAcc += moved;


        int played = 0;
        int maxPerUpdate = 2;

        while (distAcc >= stepDistance && played < maxPerUpdate) {
            distAcc -= stepDistance;
            played++;

            int i = (int)(Math.random() * steps.length);
            float pitch = 0.95f + (float)Math.random() * 0.15f;

            sfx.play(steps[i], volume, pitch);
        }
    }
}