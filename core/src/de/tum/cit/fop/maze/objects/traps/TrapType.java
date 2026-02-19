package de.tum.cit.fop.maze.objects.traps;

/**
 * It defines different types of traps available in the game.
 *
 * @author Andrii Synelnyk
 */
public enum TrapType {
    Spike, // Normal damage
    Bounce, // Knockback
    Hole, // Instant death
    Stun, // Freezes player
    Inverse // Inverts controls
}