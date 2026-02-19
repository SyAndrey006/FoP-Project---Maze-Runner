package de.tum.cit.fop.maze.save;

import de.tum.cit.fop.maze.GameState;

/**
 * Stores the complete state of a saved game:
 * levelStartData - the state at the beginning of the level (used for restarts).
 * currentSaveData - the exact state at the moment of saving.
 *
 * @author Andrii Synelnyk
 */
public class GameSaveData {
    public String mapFileName; // Name of the map

    public SaveData levelStartData; // Data at the start of the level
    public SaveData currentSaveData; // Data at the current moment

    /**
     * Default constructor.
     */
    public GameSaveData() {}

    /**
     * Creates a GameSaveData object from the current GameState.
     * Captures the map name, the level state, and creates a new {@link SaveData}
     * for the current progress.
     *
     * @param gameState The current running game state.
     * @return A populated data instance.
     */
    public static GameSaveData saveFrom(GameState gameState) {
        GameSaveData data = new GameSaveData();
        data.mapFileName = gameState.getCurrentMapFileName(); // Save map name

        data.levelStartData = gameState.getLevelStartData();
        data.currentSaveData = SaveData.saveFrom(gameState);

        return data;
    }

    /**
     * Restores the saved data into a GameState.
     * Sets the level start data for future restarts and restore everything to the current gameState.
     *
     * @param gameState The GameState to populate.
     */
    public void saveTo(GameState gameState) {
        gameState.setLevelStartData(this.levelStartData);
        this.currentSaveData.saveTo(gameState);
    }
}
