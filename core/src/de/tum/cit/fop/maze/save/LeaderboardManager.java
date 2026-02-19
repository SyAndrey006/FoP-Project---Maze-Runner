package de.tum.cit.fop.maze.save;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.save.helpers.ScoreEntry;
import de.tum.cit.fop.maze.utils.GameConfig;

import java.util.ArrayList;
import java.util.Collections;
/**
 * Manages the leaderboard, including adding new scores, saving to file, and loading from file.
 * Maintains a list of top scores.
 */
public class LeaderboardManager {
    private final Json json;
    private ArrayList<ScoreEntry> scores;
    private final String FILE_NAME = GameConfig.LEADERBOARD_FILE;

    /**
     * Constructs a new LeaderboardManager.
     * Initializes the JSON handler and loads existing scores.
     */
    public LeaderboardManager() {
        this.json = new Json();
        this.scores = new ArrayList<>();
        loadScores();
    }

    /**
     * Adds a new score entry to the leaderboard.
     * Sorts the leaderboard and keeps only the top 10 scores.
     * Automatically saves the updated leaderboard to file.
     *
     * @param entry The ScoreEntry to add.
     */
    public void addScore(ScoreEntry entry) {
        scores.add(entry);
        Collections.sort(scores);
        if (scores.size() > 10) {
            scores.remove(scores.size() - 1);
        }
        saveScores();
    }

    /**
     * Returns an ArrayList of ScoreEntry objects.
     */
    public ArrayList<ScoreEntry> getScores() {
        return scores;
    }

    /**
     * Saves the current list of scores to the leaderboard file.
     */
    private void saveScores() {
        FileHandle file = Gdx.files.local(FILE_NAME);
        file.writeString(json.toJson(scores), false);
    }

    /**
     * Loads the scores from the leaderboard file.
     * Handles potential errors during file reading or JSON parsing.
     */
    @SuppressWarnings("unchecked")
    private void loadScores() {
        FileHandle file = Gdx.files.local(FILE_NAME);
        if (file.exists())  {
            try {
                String text = file.readString();
                if (text == null || text.trim().isEmpty()) {
                    scores = new ArrayList<>();
                    return;
                }

                ArrayList<ScoreEntry> loadedScores = json.fromJson(ArrayList.class, ScoreEntry.class, text);

                if (loadedScores != null) {
                    scores = loadedScores;
                    Collections.sort(scores);
                } else {
                    scores = new ArrayList<>();
                }
            } catch (Exception e) {
                Gdx.app.error("LeaderboardManager", "Error loading scores, resetting.", e);
                scores = new ArrayList<>();
            }
        }
    }
}