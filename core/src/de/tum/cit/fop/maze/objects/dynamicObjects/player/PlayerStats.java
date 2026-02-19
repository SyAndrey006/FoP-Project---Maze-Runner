package de.tum.cit.fop.maze.objects.dynamicObjects.player;

import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Holds all statistical attributes and state flags for the player.
 * Acts as a data container for RPG elements.
 * It also handles score calculation based on these stats.
 */
public class PlayerStats {
    // Health & RPG Stats
    public int maxHealth; // The maximum amount of health the player can have.
    public int currentHealth; // The current amount of health remaining.
    public int damage; // The base damage dealt to enemies.
    public float attackHitboxWidth; // The width of the attack hitbox.
    public float attackHitboxHight; // The height of the attack hitbox.

    public int exp; // Current experience points collected.
    public int currentLevel; // Current character level.
    public int maxLevel; // The maximum level cap.
    public int levelPoints; // Skill points available to spend on upgrades.
    public int xpToNextLevel; // XP needed for next level

    // Stamina
    public float currentStamina; // Current stamina available.
    public float maxStamina; // Maximum stamina capacity.
    public float staminaRegenDelay; // Time before stamina starts regenerating after use.
    public float staminaDrainRate; // Rate at which stamina drains while sprinting.
    public float staminaRegenRate; // Rate at which stamina regenerates.

    public float attackCooldown; // Cooldown time between attacks.
    public float attackPersistence; // Duration the attack hitbox remains active.

    // Movement Stats
    public float PlayerAcc; // Walk acceleration.
    public float PlayerSprintAcc; // Acceleration while sprinting.

    // Inventory & Progress
    public int coins; // Amount of coins collected.
    public int killCount; // Total number of enemies defeated.
    public boolean hasShield; // Whether the player currently has an active shield or not.

    // Skill Tree unlocks
    public boolean hasSpeedBoost;
    public boolean hasExtraHP;
    public boolean hasStaminaMaxUpgrade;
    public boolean hasStaminaRegenUpgrade;
    public boolean hasStaminaDrainUpgrade;
    public boolean hasBiggerSword;
    public boolean hasLighterSword;


    // For Achievements
    public int stagesCleared; // Number of maze stages successfully completed.
    public int damageTaken; // Total damage received throughout the game.

    /*
     * These booleans are used for a console command.
     * If it's true then cheat is used.
     * If it's false then the game is normal.
     * These commands are saved when moving for the next level
     */
    public boolean noClip; // Disabling collision detection, allowing players to pass through solid objects like walls
    public boolean playerIgnored; // If it's true then enemy and traps ignores player

    /**
     * Constructs a new PlayerStats object with default starting values.
     */
    public PlayerStats() {
        maxHealth = 10;
        currentHealth = maxHealth;
        damage = 3;
        attackHitboxWidth = GameConfig.ATTACK_HITBOX_WIDTH;
        attackHitboxHight = GameConfig.ATTACK_HITBOX_HEIGHT;
        exp = 0;
        xpToNextLevel = 100;
        currentLevel = 1;
        maxLevel = 100;
        levelPoints = 0;

        currentStamina = 2.5f;
        maxStamina = 2.5f;
        staminaRegenDelay = 1.0f;
        staminaDrainRate = 1.0f;
        staminaRegenRate = 0.75f;

        attackCooldown = 0.5f;
        attackPersistence = 0.2f;

        PlayerAcc = 25.0f;
        PlayerSprintAcc = PlayerAcc * 2.0f;

        coins = 0;
        killCount = 0;
        hasShield = false;
        hasSpeedBoost = false;
        hasExtraHP = false;
        hasStaminaRegenUpgrade=false;
        hasStaminaDrainUpgrade=false;
        hasBiggerSword=false;
        hasLighterSword=false;

        stagesCleared = 0;
        damageTaken = 0;

        noClip = false;
        playerIgnored = false;
    }

    /**
     * Copy constructor.
     * This constructor is used when we want to make a copy of stats.
     * Used when changing to the next level, when died and during save files.
     *
     * @param other A playerStats from which we copy to our current stats
     */
    public PlayerStats(PlayerStats other) {
        this.maxHealth = other.maxHealth;
        this.currentHealth = other.currentHealth;
        this.damage = other.damage;
        this.attackHitboxWidth = other.attackHitboxWidth;
        this.attackHitboxHight = other.attackHitboxHight;
        this.exp = other.exp;
        this.xpToNextLevel = other.xpToNextLevel;
        this.currentLevel = other.currentLevel;
        this.maxLevel = other.maxLevel;
        this.levelPoints = other.levelPoints;

        this.currentStamina = other.currentStamina;
        this.maxStamina = other.maxStamina;
        this.staminaRegenDelay = other.staminaRegenDelay;
        this.staminaDrainRate = other.staminaDrainRate;
        this.staminaRegenRate = other.staminaRegenRate;

        this.attackCooldown = other.attackCooldown;
        this.attackPersistence = other.attackPersistence;

        this.PlayerAcc = other.PlayerAcc;
        this.PlayerSprintAcc = other.PlayerSprintAcc;

        this.coins = other.coins;
        this.hasShield = other.hasShield;
        this.killCount = other.killCount;

        this.hasSpeedBoost = other.hasSpeedBoost;
        this.hasExtraHP = other.hasExtraHP;
        this.hasBiggerSword= other.hasBiggerSword;
        this.hasStaminaMaxUpgrade=other.hasStaminaMaxUpgrade;
        this.hasStaminaDrainUpgrade= other.hasStaminaDrainUpgrade;
        this.hasStaminaRegenUpgrade= other.hasStaminaRegenUpgrade;
        this.hasLighterSword=other.hasLighterSword;

        this.stagesCleared = other.stagesCleared;
        this.damageTaken = other.damageTaken;

        this.noClip = other.noClip;
        this.playerIgnored = other.playerIgnored;

    }

    /**
     * Calculates score for endless mode and campaign.
     */
    public int getScore() {
        return (killCount*10)+(stagesCleared*500)+(coins*5)+(currentLevel*100)-(damageTaken*10);
    }
}
