package de.tum.cit.fop.maze.achievements;

/**
 * Represents a single achievement in the game
 * Achievements reward players for completing specific tasks and can be later viewed in the Achievement Screen in the menu
 */
public class Achievement {
    public String id;
    public String name;
    public String description;
    public boolean isUnlocked;
    public int iconIndex;

    /**
     * Default constructor for JSON
     */
    public Achievement() {}

    /**
     * Constructs a new Achievement
     *
     * @param id          The unique identifier for the achievement.
     * @param name        The display name of the achievement.
     * @param description The description of the achievement.
     * @param iconIndex   The index of the icon for this achievement.
     */
    public Achievement(String id, String name, String description, int iconIndex) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.isUnlocked = false;
        this.iconIndex=iconIndex;
    }
}
