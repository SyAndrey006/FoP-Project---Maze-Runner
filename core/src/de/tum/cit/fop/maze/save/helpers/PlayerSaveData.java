package de.tum.cit.fop.maze.save.helpers;

import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.PlayerStats;

/**
 * Save the {@link Player} object.
 * Stores the player's stats (using {@link PlayerStats}) and all other useful information about player.
 *
 * @author Andrii Synelnyk
 */
public class PlayerSaveData {
    public PlayerStats stats;

    public Vector2 pos;
    public Vector2 vel;

    private String lastInputDir;

    private String currentAttackDir;
    private float currentAttackOffsetX;
    private float currentAttackOffsetY;

    private float shieldTimer;
    private float staminaRegenTimer;
    private float attackTimer;
    private float attackPersistenceTimer;
    private float invertTimer;
    private float stunTimer;
    private float damageTimer;

    private boolean inverted;
    private boolean stunned;
    public boolean hasKey;

    private boolean showHitbox;

    /**
     * Default constructor.
     */
    public PlayerSaveData(){
    }

    /**
     * Copy constructor.
     * @param other The PlayerSaveData to copy.
     */
    public PlayerSaveData(PlayerSaveData other) {
        this.stats = new PlayerStats(other.stats);

        this.pos = other.pos.cpy();
        this.vel = other.vel.cpy();

        this.lastInputDir = other.lastInputDir;

        this.currentAttackDir = other.currentAttackDir;
        this.currentAttackOffsetX = other.currentAttackOffsetX;
        this.currentAttackOffsetY = other.currentAttackOffsetY;

        this.shieldTimer = other.shieldTimer;
        this.staminaRegenTimer = other.staminaRegenTimer;
        this.attackTimer = other.attackTimer;
        this.attackPersistenceTimer = other.attackPersistenceTimer;
        this.invertTimer = other.invertTimer;
        this.stunTimer = other.stunTimer;
        this.damageTimer = other.damageTimer;

        this.inverted = other.inverted;
        this.stunned = other.stunned;
        this.hasKey = other.hasKey;

        this.showHitbox = other.showHitbox;

    }

    /**
     * Creates a PlayerSaveData instance from the current Player entity.
     *
     * @param player The player to save.
     * @return The populated data object.
     */
    public static PlayerSaveData saveFrom(Player player) {
        PlayerSaveData data = new PlayerSaveData();

        data.stats = new PlayerStats(player.getPlayerStats());

        data.pos = player.getPos().cpy();
        data.vel = player.getVel().cpy();

        data.lastInputDir = player.getLastInputDir();

        data.currentAttackDir = player.getCurrentAttackDir();
        data.currentAttackOffsetX = player.getCurrentAttackOffsetX();
        data.currentAttackOffsetY = player.getCurrentAttackOffsetY();

        data.shieldTimer = player.getShieldTimer();
        data.staminaRegenTimer = player.getStaminaRegenTimer();
        data.attackTimer = player.getAttackTimer();
        data.attackPersistenceTimer = player.getAttackPersistenceTimer();
        data.invertTimer = player.getInvertTimer();
        data.stunTimer = player.getStunTimer();
        data.damageTimer = player.getDamageTimer();

        data.inverted = player.isInverted();
        data.stunned = player.isStunned();
        data.hasKey = player.isHasKey();

        data.showHitbox = player.isShowHitbox();

        return data;
    }

    /**
     * Applies the saved data to a player.
     * @param player The player to save.
     */
    public void saveTo(Player player) {
        player.setPlayerStats(new PlayerStats(this.stats));

        player.setPos(this.pos);
        player.setVel(this.vel);

        player.setLastInputDir(this.lastInputDir);

        player.setCurrentAttackDir(this.currentAttackDir);
        player.setCurrentAttackOffsetX(this.currentAttackOffsetX);
        player.setCurrentAttackOffsetY(this.currentAttackOffsetY);
        player.restoreAttackHitbox();

        player.setShieldTimer(this.shieldTimer);
        player.setStaminaRegenTimer(this.staminaRegenTimer);
        player.setAttackTimer(this.attackTimer);
        player.setAttackPersistenceTimer(this.attackPersistenceTimer);
        player.setInvertTimer(this.invertTimer);
        player.setStunTimer(this.stunTimer);
        player.setDamageTimer(this.damageTimer);

        player.setInverted(this.inverted);
        player.setStunned(this.stunned);
        player.setHasKey(this.hasKey);

        player.setShowHitbox(this.showHitbox);
    }
}