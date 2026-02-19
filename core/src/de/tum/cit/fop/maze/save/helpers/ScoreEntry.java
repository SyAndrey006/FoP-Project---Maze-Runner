package de.tum.cit.fop.maze.save.helpers;

import de.tum.cit.fop.maze.objects.dynamicObjects.player.PlayerStats;
/**
 * Represents a single entry in the leaderboard.
 * Contains the player's name and their score.
 */
public class ScoreEntry implements Comparable<ScoreEntry> {
    private String playerName;
    private int score;

    /**
     * Default constructor for JSON serialization.
     */
    public ScoreEntry() {}

    /**
     * Constructs a new ScoreEntry from a player name and a PlayerStats object.
     * The score is extracted from the stats.
     *
     * @param playerName The name of the player.
     * @param stats      The stats object containing the score.
     */
    public ScoreEntry(String playerName, PlayerStats stats) {
        this.playerName = playerName;
        this.score = stats.getScore();
    }

    /**
     * Gets the player's name.
     * @return The player's name.
     */
    public String getPlayerName() { return playerName; }

    /**
     * Gets the score.
     * @return The score.
     */
    public int getScore() { return score; }

    /**
     * Compares this ScoreEntry with another to sort by score in descending order.
     *
     * @param other The other ScoreEntry to compare to.
     * @return A negative integer, zero, or a positive integer as this object is less than, equal to, or greater than the specified object.
     */
    @Override
    public int compareTo(ScoreEntry other) {
        return Integer.compare(other.score, this.score);
    }
}