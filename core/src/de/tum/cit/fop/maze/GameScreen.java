package de.tum.cit.fop.maze;

import com.badlogic.gdx.*;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.Texture;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.save.GameSaveData;
import de.tum.cit.fop.maze.save.SaveData;
import de.tum.cit.fop.maze.screens.flow.GameOverScreen;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.PlayerStats;
import de.tum.cit.fop.maze.save.SaveManager;
import de.tum.cit.fop.maze.screens.flow.StageClearedScreen;
import de.tum.cit.fop.maze.screens.flow.VictoryScreen;
import de.tum.cit.fop.maze.ui.audio.FootstepController;
import de.tum.cit.fop.maze.ui.audio.SfxId;
import de.tum.cit.fop.maze.ui.hud.AchievementUI;
import de.tum.cit.fop.maze.ui.hud.Hud;
import de.tum.cit.fop.maze.ui.pause.PauseMenu;
import de.tum.cit.fop.maze.achievements.AchievementManager;
import de.tum.cit.fop.maze.utils.CameraSingleton;
import de.tum.cit.fop.maze.utils.GameConfig;
import de.tum.cit.fop.maze.utils.LevelOrder;
import de.tum.cit.fop.maze.ui.console.CommandLineUI;
import de.tum.cit.fop.maze.ui.console.GameCommandHandler;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.map.LevelGenerator;
import de.tum.cit.fop.maze.map.TileType;
import com.badlogic.gdx.math.MathUtils;
import java.util.Random;

/**
 * The GameScreen class is responsible for rendering the gameplay screen.
 * It handles the game logic and rendering of the game elements.
 */
public class GameScreen implements Screen {
    private MazeRunnerGame game;
    private GameSaveData gameData;

    private final SpriteBatch spriteBatch;
    private AssetManager assetManager;

    private OrthographicCamera camera;
    private Viewport viewport;
    private GameState gameState;

    private Hud hud;
    private PauseMenu pauseMenu;
    private boolean paused = false;

    private InputProcessor gameplayInput;

    private int lastKnownHealth;
    private int lastKnownMaxHealth;

    Player player;

    private final SaveManager saveManager;
    private final AchievementManager achievementManager;
    private AchievementUI achievementUI;

    private boolean gameOverTriggered = false;

    private boolean loadGame = false;
    private boolean survivalMode;

    private CommandLineUI cmdLine;

    private final Array<Vector2> exitCenters = new Array<>();

    private final FootstepController footsteps;
    private float timeForBlood;

    /**
     * Creates the game screen and initializes the game state (normal or survival mode).
     * If provided, loads the given saved level state.
     *
     * @param game main game instance used for shared services and screen changes
     * @param assetManager global AssetManager used to load and retrieve assets
     * @param levelStartData optional saved state to restore
     * @param survivalMode whether to start in procedural survival mode
     */
    public GameScreen(MazeRunnerGame game, AssetManager assetManager, SaveData levelStartData, boolean survivalMode) {
        this.game = game;
        this.gameData = new GameSaveData();
        this.assetManager = assetManager;
        this.survivalMode = survivalMode;

        if (!survivalMode && levelStartData == null) {
            LevelOrder.currentLevel = 0;
        }

        this.spriteBatch = new SpriteBatch();
        if (survivalMode) {
            this.gameState = new GameState(assetManager, GameConfig.MAP_PROCEDURAL, 0);
        } else {
            this.gameState = new GameState(assetManager, LevelOrder.Order[LevelOrder.currentLevel], 0);
        }

        if (levelStartData != null) {
            levelStartData.saveTo(gameState);
            gameState.setLevelStartData(new SaveData(levelStartData));
        }

        camera = CameraSingleton.getInstance();

        this.saveManager = new SaveManager(new com.badlogic.gdx.utils.Json());
        this.achievementManager = new AchievementManager(this.saveManager);

        footsteps = new FootstepController(game.getSfxManager());
    }

    /**Additional constructor which is called if we continue from a previous save*/
    public GameScreen(MazeRunnerGame game, AssetManager assetManager, boolean loadGame, boolean survivalMode) {
        this(game, assetManager, null, survivalMode);
        this.loadGame = loadGame;
    }

    /**
     * Updates and renders the game for one frame.
     * Handles pause, achievements, level transitions, camera zoom, HUD, and input.
     *
     * @param delta time passed since the last frame, in seconds
     */
    @Override
    public void render(float delta) {

        float safeDt = Math.min(delta, 0.1f);

        if (!paused) {
            gameState.update(safeDt);
            if (player != null) {
                // Check Coin Achievement
                if (player.getPlayerStats().coins >= 1000) {
                    achievementUI.showAchievement(AchievementManager.RICH_KID);
                    achievementManager.unlock(AchievementManager.RICH_KID);
                }
                // Check Key Achievement
                if (player.isHasKey()) {
                    achievementUI.showAchievement(AchievementManager.KEY_MASTER);
                    achievementManager.unlock(AchievementManager.KEY_MASTER);
                }
                // Check First Kill Achievement
                if (player.getPlayerStats().killCount >= 1) {
                    achievementUI.showAchievement(AchievementManager.FIRST_KILL);
                    achievementManager.unlock(AchievementManager.FIRST_KILL);
                    // Check Kill Count Achievement
                    if (player.getPlayerStats().killCount >= 100) {
                        achievementUI.showAchievement(AchievementManager.KILLS_10);
                        achievementManager.unlock(AchievementManager.KILLS_10);
                    }
                }
                if (player.getPlayerStats().currentLevel==2) {
                    achievementUI.showAchievement(AchievementManager.LVL_UP);
                    achievementManager.unlock(AchievementManager.LVL_UP);
                }
                if (player.getPlayerStats().currentLevel==player.getPlayerStats().maxLevel) {
                    achievementUI.showAchievement(AchievementManager.LVL_MAX);
                    achievementManager.unlock(AchievementManager.LVL_MAX);
                }

            }
        }

        if (!gameOverTriggered && gameState.isGameOver()) { // Player died Screen
            gameOverTriggered = true;
            game.getSfxManager().play(SfxId.GAME_OVER);
            if (!survivalMode) {
                game.setScreen(new GameOverScreen(game, assetManager, new SaveData(gameState.getLevelStartData()), false));
            }
            else {
                game.setScreen(new GameOverScreen(game, assetManager, new SaveData(gameState.getLevelStartData()), true));
            }
            return;
        }

        if (gameState.levelDone()) { // Change to next level
            PlayerStats savedStats = new PlayerStats(player.getPlayerStats()); // Save current player Stats


            int nextIndex = LevelOrder.currentLevel + 1;
            savedStats.stagesCleared += 1;

            if (!survivalMode) {
                if (nextIndex >= LevelOrder.Order.length) {
                    game.setScreen(new VictoryScreen(game, assetManager, achievementManager, player.getPlayerStats()));
                    dispose();
                    return;
                }
            }

            gameState.dispose();

            if (survivalMode) {
                gameState = new GameState(assetManager, GameConfig.MAP_PROCEDURAL, 0);
            } else {
                LevelOrder.currentLevel = nextIndex;
                gameState = new GameState(assetManager, LevelOrder.Order[LevelOrder.currentLevel], 0);
            }

            for (var entity : gameState.getGameEntities()) {
                if (entity instanceof Player) {
                    this.player = (Player) entity;
                    footsteps.reset(player.getPos());
                    break;
                }
            }

            player.setPlayerStats(new PlayerStats(savedStats)); // load stats a new player stats

            scaleEnemiesDifficulty(gameState, player.getPlayerStats().stagesCleared); // Make enemies stronger for level number

            gameState.setLevelStartData(SaveData.saveFrom(gameState));

            // Player changed, so refresh gameplay input
            this.gameplayInput = player.getInputProcessor();

            // Update HUD immediately
            lastKnownHealth = -1;

            rebuildExitCenters();

            game.setScreen(new StageClearedScreen(game, assetManager, this));
            game.getSfxManager().play(SfxId.STAGE_CLEARED);
            return;
        }

        float defaultScreen = 1f;
        float zoomOut = 1.5f;
        float zoomStaminaDrainRate = 1.5f;

        if (player.getPlayerStats().currentStamina > 0 && Gdx.input.isKeyPressed(MazeRunnerGame.controlScheme.Zoom) ) {
            camera.zoom = zoomOut;
            hud.zoomArrow(false);

            player.getPlayerStats().currentStamina -= zoomStaminaDrainRate * safeDt;
            if (player.getPlayerStats().currentStamina < 0) {
                player.getPlayerStats().currentStamina = 0.0f;
            }
            player.setStaminaRegenTimer(player.getPlayerStats().staminaRegenDelay);
        }
        else if (player.getPlayerStats().currentStamina < 0.1f && Gdx.input.isKeyPressed(MazeRunnerGame.controlScheme.Zoom) ) {
            camera.zoom = defaultScreen;
            hud.zoomArrow(true);
            player.setStaminaRegenTimer(player.getPlayerStats().staminaRegenDelay);

        }
        else {
            camera.zoom = defaultScreen;
            hud.zoomArrow(true);
        }

        camera.update(); // Update the camera

        // Set up and begin drawing with the sprite batch
        spriteBatch.setProjectionMatrix(camera.combined);

        if (paused) {
            gameState.renderBackground(spriteBatch, 0);
        } else {
            gameState.renderBackground(spriteBatch, safeDt);
        }

        viewport.apply();
        spriteBatch.setProjectionMatrix(camera.combined);

        // start drawing
        spriteBatch.begin();

        if (paused) {
            gameState.render(spriteBatch, 0);
        }
        else{
            gameState.render(spriteBatch, safeDt);
        }


        spriteBatch.end();

        // Update HUD state first so it draws current data this frame
        if (player != null) {
            Vector2 p = player.getPos();
            if((player.isLeftPressed() || player.isDownPressed() || player.isUpPressed() || player.isRightPressed()) && !player.getPlayerStats().noClip){
                footsteps.update(p, !paused);
            }

            if(player.getPlayerStats().maxHealth != lastKnownMaxHealth){
                hud.setMaxHP(player.getPlayerStats().maxHealth);
                lastKnownMaxHealth = player.getPlayerStats().maxHealth;
            }

            if (player.getPlayerStats().currentHealth != lastKnownHealth) {
                hud.setLives(player.getPlayerStats().currentHealth);

                // Check First Blood Achievement
                if (player.getPlayerStats().currentHealth <= lastKnownHealth) {
                    achievementUI.showAchievement(AchievementManager.FIRST_BLOOD);
                    achievementManager.unlock(AchievementManager.FIRST_BLOOD);

                }
                lastKnownHealth = player.getPlayerStats().currentHealth;

            }

            timeForBlood+=delta;

            float s = 0.7f * MathUtils.sin(timeForBlood * 4.5f) + 0.3f * MathUtils.sin(timeForBlood * 7.3f);
            hud.getBlood().getColor().a = 0.22f + 0.22f * (0.5f + 0.5f * s);

            hud.setKeyFound(player.isHasKey());
            hud.setStamina(player.getPlayerStats().currentStamina, player.getPlayerStats().maxStamina);
            hud.setCoins(player.getPlayerStats().coins);
            hud.setXp(player.getPlayerStats().exp, player.getPlayerStats().xpToNextLevel);
            hud.setLevel(player.getPlayerStats().currentLevel);

            //exit arrow update
            updateExitArrow();
        } else {
            hud.setExitArrowVisible(false);
        }


        // Draw HUD
        hud.getStage().getViewport().apply();
        hud.render(safeDt);



        // Check for escape key press to go back to the menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (cmdLine.isOpen()) {
                cmdLine.close();
                Gdx.input.setInputProcessor(gameplayInput);
                player.resetMovement();
            }else {
                setPaused(!paused);
            }

        }

        // Check for escape key press to start the command line
        if (Gdx.input.isKeyJustPressed(MazeRunnerGame.controlScheme.cmd)) {
            if (!paused && !cmdLine.isOpen()) {
                player.resetMovement();
                cmdLine.open();
                Gdx.input.setInputProcessor(cmdLine.getStage());
            }
        }

        if (paused) {
            pauseMenu.getStage().getViewport().apply();
            pauseMenu.render(safeDt);
        }

        cmdLine.render(safeDt);
        achievementUI.render(safeDt);

    }


    /**
     * Updates viewports and UI elements when the window size changes.
     *
     * @param width new screen width
     * @param height new screen height
     */
    @Override
    public void resize(int width, int height) {
        // update viewport during the resizing
        if (viewport != null) {
            viewport.update(width, height, false);
            hud.resize(width, height);
            pauseMenu.resize(width, height);
            cmdLine.resize(width, height);
        }
    }

    /**
     * Pause the game: display pause menu, give up control to the pause menu, reset player's movement.
     */
    @Override
    public void pause() {
        pauseMenu.setVisible(paused);
        Gdx.input.setInputProcessor(paused ? pauseMenu.getStage() : gameplayInput);
        player.resetMovement();
    }

    /** The following method is a part of the GameScreen interface but are not used in this screen.*/
    @Override
    public void resume() {
    }

    /**
     * Called when the screen becomes active:
     * - Syncs viewport,
     * - Finds the player,
     * - optionally loads a save,
     * - initializes or resizes HUD/UI overlays,
     * - sets input back to gameplay.
     */
    @Override
    public void show() {
        int w = Gdx.graphics.getWidth();
        int h = Gdx.graphics.getHeight();

        // set the size of view screen with the size from GameConfig
        if (viewport == null) {
            viewport = new ExtendViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, camera);
        }
        viewport.update(w, h, false);

        for (GameEntity e : gameState.getGameEntities()) {
            if (e instanceof Player player) {
                this.player = player;
                break;
            }
        }
        if (this.player != null) {
            footsteps.reset(this.player.getPos());
        }

        if (loadGame) {
            if (survivalMode){
                loadGame(GameConfig.SURVIVAL_WORLD_SAVE_FILE);
            }
            else{
                loadGame(GameConfig.WORLD_SAVE_FILE);
            }
            loadGame = false;
        }

        if (hud == null) {
            rebuildExitCenters();

            hud = new Hud(assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class), player.getPlayerStats().maxHealth, assetManager);
            hud.setLives(player.getPlayerStats().currentHealth);
            lastKnownHealth = player.getPlayerStats().currentHealth;

            float hudW = hud.getStage().getViewport().getWorldWidth();
            float hudH = hud.getStage().getViewport().getWorldHeight();
            Skin skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);

            gameplayInput = player.getInputProcessor();
            pauseMenu = new PauseMenu(skin, hudW, hudH, game, this);

            cmdLine = new CommandLineUI(skin, new GameCommandHandler(this), hudW, hudH);
            achievementUI = new AchievementUI(achievementManager, skin, hudW, hudH);
        } else{
            //resize to the current window, when coming back from another screen
            hud.resize(w, h);
            pauseMenu.resize(w, h);
            cmdLine.resize(w, h);
        }

        if (gameplayInput == null && player != null) {
            gameplayInput = player.getInputProcessor();
        }
        Gdx.input.setInputProcessor(gameplayInput);
    }

    /** The following method is a part of the GameScreen interface but are not used in this screen.*/
    @Override
    public void hide() {
    }

    /**
     * frees up resources by disposing of gameState, hud, pause menu and command line (console).
     */
    @Override
    public void dispose() {
        gameState.dispose();
        hud.dispose();
        pauseMenu.dispose();
        cmdLine.dispose();
    }

    /**
     * This function is to make enemy stronger each level
     *
     * @param gameState - Current game
     * @param difficultyLevel - It is number of completed levels
     */
    private void scaleEnemiesDifficulty(GameState gameState, int difficultyLevel) {
        if (difficultyLevel <= 0) return;

        int hpBuff = difficultyLevel * 2;
        int damageBuff = difficultyLevel/5;
        int expBuff = difficultyLevel * 5;

        for (GameEntity entity : gameState.getGameEntities()) {
            if (entity instanceof Enemy) {
                Enemy enemy = (Enemy) entity;

                enemy.getEnemyStats().maxHealth += hpBuff;
                enemy.getEnemyStats().currentHealth = enemy.getEnemyStats().maxHealth;
                enemy.getEnemyStats().damage += damageBuff;
                enemy.getEnemyStats().droppedEXP += expBuff;

                System.out.println("Enemy buffed! HP: " + enemy.getEnemyStats().maxHealth + " Dmg: " + enemy.getEnemyStats().damage);
            }
        }
    }

    /**
     * Sets game pause state.
     * Calls the method to pause the game.
     *
     * @param paused current pause state.
     */
    public void setPaused(boolean paused){
        this.paused = paused;
        pause();
    }

    /**
     * Saves the current game state to disk.
     * Uses a separate save file for survival mode.
     */
    public void saveGame() {
        if (gameState == null || player == null) return;

        gameData = GameSaveData.saveFrom(gameState);

        if (survivalMode ){
            saveManager.saveGame(gameData, GameConfig.SURVIVAL_WORLD_SAVE_FILE);
        }
        else{
            saveManager.saveGame(gameData, GameConfig.WORLD_SAVE_FILE);
        }
        Gdx.app.log("GameScreen", "Game Saved: Current State + Level Start State");
    }

    /**
     * Loads a saved game from the given file and rebuilds the game state.
     * Updates the current level/mode, restores player and HUD, and refreshes input.
     *
     * @param saveFileName save file to load
     */
    public void loadGame(String saveFileName) {
        gameData = saveManager.loadState(GameSaveData.class, saveFileName);

        if (gameData != null) {
            if (this.gameState != null) this.gameState.dispose();

            this.gameState = new GameState(assetManager, gameData.mapFileName, gameData.currentSaveData.seed);

            if (gameData.mapFileName != GameConfig.MAP_PROCEDURAL) {
                survivalMode = false;
                for (int i = 0; i < LevelOrder.Order.length; i++) {
                    if (LevelOrder.Order[i].equals(gameData.mapFileName)) {
                        LevelOrder.currentLevel = i;
                        break;
                    }
                }
            }
            else{
                survivalMode = true;
            }

            gameData.saveTo(this.gameState);

            for (GameEntity e : gameState.getGameEntities()) {
                if (e instanceof Player p) {
                    this.player = p;
                    break;
                }
            }
            this.gameplayInput = player.getInputProcessor();
            rebuildExitCenters();

            if (hud != null) {
                int currentStage = player.getPlayerStats().stagesCleared + 1;
                String title = "Stage " + currentStage;
                hud.showFadeText(title);
            }

            Gdx.app.log("GameScreen", "Game Loaded Successfully!");
        } else {
            Gdx.app.log("GameScreen", "No save file found.");
        }
    }

    /**
     * Clears old exits.
     * Iterates through all tiles and adds exit tiles to the list.
     */
    private void rebuildExitCenters() {
        exitCenters.clear();

        Level level = gameState.getCurrentLevel();
        if (level == null) return;

        TileType[] tiles = level.getTiles();
        int w = level.getWidth();
        int h = level.getHeight();
        Vector2 origin = level.getWorldPos();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (tiles[i] == TileType.Exit) {
                    // store world center of the exit tile
                    exitCenters.add(new Vector2(origin.x + x, origin.y + y));
                }
            }
        }

    }

    /**
     * Loops over every exit tile in the list and computes the distance between the exit and the player.
     * Stores the minimal distance and calculates the angle.
     * Sets the arrow to the calculated angle to face the nearest exit.
     */
    private void updateExitArrow() {
        if (hud == null) return;

        if (player == null || exitCenters.size == 0) {
            hud.setExitArrowVisible(false);
            return;
        }

        Vector2 p = player.getPos();

        float bestD2 = Float.MAX_VALUE;
        float bestDx = 0f;
        float bestDy = 0f;

        for (int i = 0; i < exitCenters.size; i++) {
            Vector2 e = exitCenters.get(i);
            float dx = e.x - p.x;
            float dy = e.y - p.y;
            float d2 = dx * dx + dy * dy;

            if (d2 < bestD2) {
                bestD2 = d2;
                bestDx = dx;
                bestDy = dy;
            }
        }

        float angleDeg = MathUtils.atan2(bestDy, bestDx) * MathUtils.radiansToDegrees;

        hud.setExitArrowVisible(true);
        hud.setExitArrowAngle(angleDeg);
    }

    /**
     * Generates a new procedural level for survival mode using a random seed.
     *
     * @return the generated level
     */
    private Level generateProceduralLevel() {
        assetManager.load(GameConfig.FILE_TILES, Texture.class);
        assetManager.finishLoading();
        Texture tileTexture = assetManager.get(GameConfig.FILE_TILES, Texture.class);
        long seed = new Random().nextLong();
        Gdx.app.log("GameScreen", "Generating survival level with seed: " + seed);
        return new LevelGenerator(seed, tileTexture).generate();
    }

    /**
     * @return returns a player instance.
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * @return returns the list of all stored exit centers.
     */
    public Array<Vector2> getExitCenters() {
        return exitCenters;
    }

    public GameState getGameState() {
        return gameState;
    }

    /**
     * @return achievement manager instance.
     */
    public AchievementManager getAchievementManager() {
        return achievementManager;
    }

    /**
     * @return returns achievementUI instance.
     */
    public AchievementUI getAchievementUI() {
        return achievementUI;
    }

    /**
     * @return returns survival mode flag.
     */
    public boolean isSurvivalMode() {
        return survivalMode;
    }

    // Additional methods and logic can be added as needed for the game screen

}
