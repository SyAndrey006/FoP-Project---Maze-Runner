package de.tum.cit.fop.maze;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

import de.tum.cit.fop.maze.gfx.StarfieldShader;
import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.map.LevelGenerator;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.mobs.Enemy;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.save.SaveData;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * GameState
 * This function maintains state for a currently running game
 */
public class GameState implements Disposable {
    //Map
    private String currentMapFileName;
    public long seed;
    private SaveData levelStartData;

    private Level currentLevel;

    private List<GameEntity> gameEntities;
    private AssetManager assetManager;
    private Player playerEntity;

    private StarfieldShader backgroundShader;


    /**
     * Creates a new game state by loading required assets and shaders, then loading either a
     * procedural level (using the given seed or a random one) or a fixed level from a map file.
     * Finally, initializes the level entities and stores the initial state snapshot.
     *
     * @param assetManager the global AssetManager
     * @param levelName the name of the level to load
     * @param seed the seed for randomness
     */
    public GameState(AssetManager assetManager, String levelName, long seed) {
        this.assetManager = assetManager;
        this.currentMapFileName = levelName;
        this.gameEntities = new ArrayList<>();

        String fragmentSource = Gdx.files.internal("shaders/background_frag.glsl").readString();
        String vertexSource = Gdx.files.internal("shaders/background_vert.glsl").readString();
         
        this.backgroundShader = new StarfieldShader(vertexSource, fragmentSource);

        loadAssets();

        if (currentMapFileName.equals(GameConfig.MAP_PROCEDURAL)) {
            Texture tileTexture = assetManager.get(GameConfig.FILE_TILES, Texture.class);
            if (seed == 0) {
                this.seed = new Random().nextLong();
            }
            else {
                this.seed = seed;
            }
            this.currentLevel = new LevelGenerator(this.seed, tileTexture).generate();

        }
        else {
            this.seed = 0;
            this.currentLevel = Level.load(assetManager.get(GameConfig.FILE_TILES, Texture.class), currentMapFileName);
        }
        initLevelState();
    }

    /**
     * Initializes the level by loading required assets, creating all entities,
     * identifying the player, and saving the initial level state.
     */
    private void initLevelState() {
        // Load Texture for the trap
        currentLevel.getTrapManager().loadAssets(assetManager);

        // Load Textures for the loot
        currentLevel.getLootManager().loadAssets(assetManager);

        currentLevel.process(gameEntities);
        for (int i = 0; i < gameEntities.size(); i++) {
            var entity = gameEntities.get(i);
            entity.loadAssets(assetManager);
            if (entity instanceof Player) {
                playerEntity = (Player) entity;
            }
        }

        levelStartData = SaveData.saveFrom(this);
    }

    /**
     * Checks if the player has lost.
     * @return boolean representing if the player has lost.
     */
    public boolean isGameOver() {
        if (playerEntity == null) {
            return false;
        }
        return playerEntity.isDead();
    }

    /**
     * Checks whether or not the level is done, so that we can advance to the next one.
     */
    public boolean levelDone() {
        return playerEntity.isLevelDone();
    }

    /**
     * Loads assets in the asset manager.
     */
    private void loadAssets() {
        assetManager.load(GameConfig.FILE_TILES, Texture.class);
        assetManager.load(GameConfig.FILE_CHARACTER, Texture.class);
        assetManager.load(GameConfig.FILE_SHIELD, Texture.class);
        assetManager.load(GameConfig.FILE_MOBS, Texture.class);
        assetManager.load(GameConfig.FILE_LOOT, Texture.class);
        assetManager.load(GameConfig.FILE_TRAPS, Texture.class);
        assetManager.load(GameConfig.FILE_ACHIEVEMENTS, Texture.class);
        assetManager.finishLoading();
    }

    /**
     * Frees up resources once the game state is not needed by unloading assets from the asset manager and disposing of shaders.
     */
    @Override
    public void dispose() {
        assetManager.unload(GameConfig.FILE_TILES);
        assetManager.unload(GameConfig.FILE_CHARACTER);
        assetManager.unload(GameConfig.FILE_SHIELD);
        assetManager.unload(GameConfig.FILE_MOBS);
        assetManager.unload(GameConfig.FILE_LOOT);
        assetManager.unload(GameConfig.FILE_TRAPS);
        assetManager.unload(GameConfig.FILE_ACHIEVEMENTS);
        if (backgroundShader != null) {
            backgroundShader.dispose();
        }
	}


    /**
     * Updates the level and all active entities for the current frame.
     *
     * @param dt time passed since the last frame, in seconds.
     */
    public void update(float dt) {
        currentLevel.update(gameEntities);
        for (int i = 0; i < gameEntities.size(); i++) {
            GameEntity gameEntity = gameEntities.get(i);
            gameEntity.update(gameEntities, this.currentLevel, dt);
        }
    }

    
    /**
     * renders the game state
     *
     * @param spriteBatch
     * @param dt
     */
    public void render(SpriteBatch spriteBatch, float dt) {
        // Render maze
        currentLevel.render(spriteBatch);

        // Render Enemies
        for (GameEntity entity : gameEntities) {
            if (entity instanceof Enemy) {
                entity.render(spriteBatch, dt);
            }
        }

        // Draw Player
        playerEntity.render(spriteBatch, dt);
    }

    /** 
     * Renders the background
     */
    public void renderBackground(SpriteBatch spriteBatch, float dt) {
        int width = Gdx.graphics.getBackBufferWidth();
        int height = Gdx.graphics.getBackBufferHeight();
        backgroundShader.iResolution[0] = width;
        backgroundShader.iResolution[1] = height;
        backgroundShader.iTime += dt;
        backgroundShader.renderToFrameBuffer(width, height);

        Gdx.gl.glViewport(0, 0, width, height);
        spriteBatch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, width, height));
        spriteBatch.begin();
        spriteBatch.disableBlending();
        backgroundShader.drawFrameBuffer(spriteBatch, width, height);
        spriteBatch.enableBlending();
        spriteBatch.end();
    }

    public String getCurrentMapFileName() {
        return currentMapFileName;
    }

    public long getSeed() {
        return seed;
    }

    public Level getCurrentLevel() {
        return currentLevel;
    }

    public List<GameEntity> getGameEntities() {
        return gameEntities;
    }

    public Player getPlayerEntity(){
        return playerEntity;
    }

    public SaveData getLevelStartData() {
        return levelStartData;
    }

    public void setLevelStartData(SaveData levelStartData) {
        this.levelStartData = levelStartData;
    }

}
