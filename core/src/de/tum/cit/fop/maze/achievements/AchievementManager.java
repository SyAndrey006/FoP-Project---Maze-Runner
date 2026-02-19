package de.tum.cit.fop.maze.achievements;

import com.badlogic.gdx.Gdx;
import de.tum.cit.fop.maze.save.SaveManager;
import de.tum.cit.fop.maze.utils.GameConfig;

import java.util.ArrayList;

/**
 * Manages the collection, unlocking, and persistence of achievements.
 * This class handles checking for achievement conditions and saving progress.
 */
public class AchievementManager {
    private ArrayList<Achievement> achievements;
    private final SaveManager saveManager;
    private final String FILE_NAME = GameConfig.ACHIEVEMENTS_FILE;


    /**
     * Below are the IDs for the Achievements we came up with.
     */
    public static final String FIRST_BLOOD = "FIRST_BLOOD";
    public static final String LVL_UP = "LVL_UP";
    public static final String KEY_MASTER = "KEY_MASTER";
    public static final String RICH_KID = "RICH_KID";
    public static final String NO_DAMAGE = "PERFECT";
    public static final String LEVEL_1_COMPLETE = "LEVEL_1_COMPLETE";
    public static final String GAME_COMPLETE = "GAME_COMPLETE";
    public static final String FIRST_KILL = "FIRST_KILL";
    public static final String KILLS_10 = "SERIAL_KILLER";
    public static final String LVL_MAX = "LVL_99";

    /**
     * A Constructor.
     * Loads existing achievements from storage or initializes defaults if none exist.
     *
     * @param saveManager The SaveManager instance used for persisting achievement data.
     */
    public AchievementManager(SaveManager saveManager) {
        this.saveManager = saveManager;
        this.achievements = new ArrayList<>();

        loadAchievements();

        if (achievements.isEmpty()) {
            initDefaultAchievements();
            saveAchievements();
        }
    }

    /**
     * Initializes the list of Achievements
     */
    private void initDefaultAchievements() {
        achievements.add(new Achievement(FIRST_BLOOD, "First Blood", "Lose Your First Life", 1));
        achievements.add(new Achievement(KEY_MASTER, "Cartomancer", "Find The Access Card", 2));
        achievements.add(new Achievement(RICH_KID, "Rich Kid", "Collect 1000 Coins",3 ));
        achievements.add(new Achievement(NO_DAMAGE, "Perfect", "Win Without Taking Damage",4));
        achievements.add(new Achievement(LEVEL_1_COMPLETE, "Climbing Up the Walls", "Complete Stage 1",5));
        achievements.add(new Achievement(GAME_COMPLETE, "Free?", "Complete The Evaluation Process",6));
        achievements.add(new Achievement(FIRST_KILL, "Self Defense", "Kill Your First Enemy",7));
        achievements.add(new Achievement(KILLS_10, "Humanity's Strongest Soldier", "Kill 100 Enemies",8));
        achievements.add(new Achievement(LVL_MAX, "Go Touch Some Grass", "No, Seriously. You Need To Go Out",9));
        achievements.add(new Achievement(LVL_UP, "Fitter Happier", "Level Up",10));

    }

    /**
     * Unlocks an achievement with the specified ID.
     * If the achievement is already unlocked, this method does nothing.
     * Upon unlocking, the achievement state is saved.
     *
     * @param achievementId The unique ID of the achievement to unlock.
     */
    public void unlock(String achievementId) {
        for (Achievement a : achievements) {
            if (a.id.equals(achievementId)) {
                if (!a.isUnlocked) {
                    a.isUnlocked = true;
                    Gdx.app.log("Achievements", "UNLOCKED: " + a.name);
                    saveAchievements();
                }
                return;
            }
        }
    }

    /**
     * Saves the current state of achievements to ACHIEVEMENTS_FILE.
     */
    private void saveAchievements() {
        saveManager.saveGame(achievements, FILE_NAME);
    }

    /**
     * Loads the state of achievements from ACHIEVEMENTS_FILE.
     */
    @SuppressWarnings("unchecked")
    private void loadAchievements() {
        ArrayList<Achievement> loaded = saveManager.loadState(ArrayList.class, FILE_NAME);
        if (loaded != null) {
            this.achievements = loaded;
        }
    }

    /**
     * Returns the list of all achievements.
     */
    public ArrayList<Achievement> getAchievements() {
        return achievements;
    }
}
