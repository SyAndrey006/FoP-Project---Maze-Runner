package de.tum.cit.fop.maze.save.helpers;

import de.tum.cit.fop.maze.objects.traps.Trap;
import de.tum.cit.fop.maze.objects.traps.trapTypes.*;

/**
 * Save {@link Trap} objects.
 * Stores the trap's map index, type and all other useful information about trap.
 *
 * @author Andrii Synelnyk
 */
public class TrapSaveData {
    public int index;
    public String typeName;
    public float triggerTimer;

    private boolean showHitbox;

    // Only for baunce trap
    public float disabledTimer;

    // Only for Spike trap
    public float activeTimer;

    /**
     * Default constructor.
     */
    public TrapSaveData() {}

    /**
     * Creates a TrapSaveData instance from an existing Trap.
     * Captures general trap state and specific subclass fields.
     *
     * @param index The map tile index of the trap.
     * @param trap  The trap entity to save.
     * @return The populated data object.
     */
    public static TrapSaveData saveFrom(int index, Trap trap) {
        TrapSaveData data = new TrapSaveData();
        data.index = index;
        data.typeName = trap.getType().name();
        data.triggerTimer = trap.getTriggerTimer();

        data.showHitbox = trap.getShowHitbox();

        if (trap instanceof BounceTrap bounceTrap) {
            data.disabledTimer = bounceTrap.getDisabledTimer();
        }
        else if (trap instanceof SpikeTrap spikeTrap) {
            data.activeTimer = spikeTrap.getActiveTimer();

        }

        return data;
    }

    /**
     * Applies the saved data to an existing trap.
     * @param trap The player to save.
     */
    public void saveTo(Trap trap) {
        trap.setTriggerTimer(this.triggerTimer);

        trap.setShowHitbox(this.showHitbox);

        if (trap instanceof BounceTrap && this.typeName.equals("Bounce")) {
            ((BounceTrap) trap).setDisabledTimer(this.disabledTimer);
        }
        else if (trap instanceof SpikeTrap spikeTrap && this.typeName.equals("Spike")) {
            spikeTrap.setActiveTimer(this.activeTimer);
        }
    }
}