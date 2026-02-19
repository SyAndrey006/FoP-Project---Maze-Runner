package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;

import com.badlogic.gdx.audio.Sound;
import de.tum.cit.fop.maze.screens.settings.SoundScreen;
import de.tum.cit.fop.maze.ui.audio.MusicId;
import de.tum.cit.fop.maze.ui.audio.MusicManager;
import de.tum.cit.fop.maze.ui.audio.SFXManager;
import de.tum.cit.fop.maze.utils.ControlScheme;
import de.tum.cit.fop.maze.utils.Services;
import games.spooky.gdx.nativefilechooser.NativeFileChooser;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch and Skin.
 */
public class MazeRunnerGame extends Game {

    public static ControlScheme controlScheme;

    // Screens
    private MenuScreen menuScreen;
    private GameScreen gameScreen;
    private AssetManager assetManager;
    private MusicManager musicManager;
    private SFXManager sfxManager;

    private static final String PREFS_NAME = "maze_audio_settings";
    private Preferences prefs;
    private static final String KEY_MASTER = "vol_master";
    private static final String KEY_MUSIC = "vol_music";
    private static final String KEY_SFX = "vol_sfx";


    /**
     * Constructor for MazeRunnerGame.
     * @param fileChooser The file chooser for the game, typically used in desktop environment.
     */
    public MazeRunnerGame(NativeFileChooser fileChooser) {
        super();
    }

    /**
     * Called when the game is created. Initializes the SpriteBatch and Skin.
     * Loads needed music and sfx assets, loads saved volume from preferences, starts playing music.
     */
    @Override
    public void create() {
        // Play some background music
        // Background sound
        assetManager = new AssetManager();
        controlScheme = ControlScheme.load();
        musicManager = new MusicManager(assetManager);
        sfxManager = new SFXManager(assetManager);

        assetManager.load("music/intro.mp3", Music.class);
        assetManager.load("music/gameplayx11.mp3", Music.class);
        assetManager.load("music/the_end.mp3", Music.class);

        assetManager.load("sfx/lifeLost.mp3", Sound.class);
        assetManager.load("sfx/card_pickup.ogg", Sound.class);
        assetManager.load("sfx/freeze.mp3", Sound.class);
        assetManager.load("sfx/bounce.mp3", Sound.class);
        assetManager.load("sfx/gravity.ogg", Sound.class);
        assetManager.load("sfx/gameover.mp3", Sound.class);
        assetManager.load("sfx/stagecleared1.mp3", Sound.class);
        assetManager.load("sfx/saber1.mp3", Sound.class);
        assetManager.load("sfx/saber2.mp3", Sound.class);

        assetManager.load("sfx/footstep0.ogg", Sound.class);
        assetManager.load("sfx/footstep1.ogg", Sound.class);
        assetManager.load("sfx/footstep2.ogg", Sound.class);
        assetManager.load("sfx/footstep3.ogg", Sound.class);
        assetManager.load("sfx/footstep4.ogg", Sound.class);

        assetManager.finishLoading();

        musicManager.play(MusicId.MENU);

        Services.game = this;
        Services.assetManager = assetManager;
        Services.sfxManager = sfxManager;
        Services.musicManager = musicManager;

        this.prefs = Gdx.app.getPreferences(PREFS_NAME);
        float master = prefs.getFloat(KEY_MASTER, sfxManager.getMasterVolume());
        float music = prefs.getFloat(KEY_MUSIC, musicManager.getMusicVolume());
        float sfx = prefs.getFloat(KEY_SFX, sfxManager.getSfxVolume());

        SoundScreen.applyVolumes(master, music, sfx);

        goToMenu(); // Navigate to the menu screen
    }

    /**
     * Switches to the menu screen.
     */
    public void goToMenu() {
        this.setScreen(new MenuScreen(this, assetManager)); // Set the current screen to MenuScreen
        if (gameScreen != null) {
            gameScreen.dispose(); // Dispose the game screen if it exists
            gameScreen = null;
        }
    }

    /**
     * Sets a screen as the current screen.
     * Updates the music manager.
     *
     * @param screen is the screen to be set as the current screen.
     */
    @Override
    public void setScreen(Screen screen){
        super.setScreen(screen);
        musicManager.onScreenChanged(screen);
    }

    /**
     * Cleans up resources when the game is disposed.
     */
    @Override
    public void dispose() {
        getScreen().hide(); // Hide the current screen
        getScreen().dispose(); // Dispose the current screen
        assetManager.dispose();
    }

    /**
     * @return asset manager.
     */
    public AssetManager getAssetManager() {
        return assetManager;
    }

    /**
     * @return music manager.
     */
    public MusicManager getMusicManager() {
        return musicManager;
    }

    /**
     * @return sfx manager.
     */
    public SFXManager getSfxManager() {
        return sfxManager;
    }
}
