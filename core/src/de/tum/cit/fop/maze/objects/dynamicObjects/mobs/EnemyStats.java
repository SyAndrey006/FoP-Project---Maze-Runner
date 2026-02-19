package de.tum.cit.fop.maze.objects.dynamicObjects.mobs;

import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Represents the statistical attributes and configuration for an enemy entity.
 * Acts as a data container holding values for health, damage etc.
 *
 * @author Andrii Synelnyk
 */

public class EnemyStats {
    public int maxHealth; // The maximum HP the enemy can have.
    public int currentHealth; // The current HP of the enemy.
    public int damage; // The amount of damage this enemy deals to the player upon collision or attack.

    public int droppedEXP; // The amount of experience points (EXP) dropped when this enemy is defeated.

    public float runSpeed; // The movement speed of the enemy when chasing the player.
    public float patrolSpeed; // The movement speed of the enemy when patrolling.
    public float visionRadius; // The radius within which the enemy can detect the player.
    public float patrolRadius; // The maximum distance from the base position the enemy can wander during patrol.

    public float patrolPause; // The duration the enemy pauses at a patrol point before moving to the next one.
    public float attackCooldown; // The cooldown period  between consecutive attacks.
    public float searchDuration; // The duration the enemy searches for the player after losing line of sight.
    public float respawnDelay; // The time required for the enemy to respawn after death.

    /**
     * Constructs a new EnemyStats object with default values.
     */
    public EnemyStats() {
        maxHealth = 10;
        currentHealth = maxHealth;
        damage = 1;

        droppedEXP = 10;

        runSpeed = GameConfig.ENEMY_SPRINT_SPEED;
        patrolSpeed = GameConfig.ENEMY_SPEED;
        visionRadius = 4.0f;
        patrolRadius = 3.0f;

        patrolPause = 1.0f;
        attackCooldown = 1.0f;
        searchDuration = 2.0f;
        respawnDelay = 10.0f;
    }

}
