package de.tum.cit.fop.maze.utils;

/**
 * Manages the sequential progression of the game's campaign mode.
 * Acts as a registry of levels for campaign game.
 */
public class LevelOrder {
    public static int currentLevel = 0;
    public static String[] Order = {
        "level-1.properties",
        "level-2.properties",
        "level-3.properties",
        "level-4.properties",
        "level-5.properties",
    };
}
