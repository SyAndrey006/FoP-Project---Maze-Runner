package de.tum.cit.fop.maze.screens.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.ui.audio.MusicManager;
import de.tum.cit.fop.maze.ui.audio.SFXManager;
import de.tum.cit.fop.maze.utils.GameConfig;
import de.tum.cit.fop.maze.utils.Services;

/**
 * A screen to allow user to change volume.
 * Saves the volume values in LibGDX preferences.
 * Applies changes dynamically to audio managers.
 * Accessible from {@link SettingsScreen}.
 */
public class SoundScreen extends AbstractScreen {

    private static final String PREFS_NAME = "maze_audio_settings";
    private static final String KEY_MASTER = "vol_master";
    private static final String KEY_MUSIC = "vol_music";
    private static final String KEY_SFX = "vol_sfx";

    private final Preferences prefs;

    private final Screen previousScreen;

    private Skin skin;


    private final SFXManager sfxManager;
    private final MusicManager musicManager;

    /**
     * A constructor for this screen.
     * Initializes the game, asset manager, old screen, skin, sfx manager, music manager, preferences.
     * Calls a method to create UI for this screen.
     *
     * @param game is an instance of the game.
     * @param assetManager is an instance of the asset manager.
     * @param previousScreen is an old screen to return to after closing setting (either menu or game).
     */
    public SoundScreen(MazeRunnerGame game, AssetManager assetManager, Screen previousScreen) {
        super(game, assetManager);
        this.previousScreen = previousScreen;

        this.skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);

        this.sfxManager = game.getSfxManager();
        this.musicManager = game.getMusicManager();
        this.prefs = Gdx.app.getPreferences(PREFS_NAME);

        createUI();
    }

    /**
     * Creates UI for this screen:
     * - Creates a table to contain UI elements.
     * - Creates labels responsible for displaying type of volume.
     * - Creates slides representing the current volume.
     * - Creates labels responsible for displaying the current volume value in percentage format.
     * - Adds listeners to sliders to change the volume and apply it to audio managers.
     * - Creates a button for returning to the Settings screen
     * - Fills the table with UI elements.
     */
    @Override
    protected void createUI() {
        Table table = new Table();
        table.setFillParent(true);
        table.defaults().pad(6);

        Label title = new Label("Sound", skin);
        title.setFontScale(1.5f);

        // Sliders
        Slider masterSlider = new Slider(0f, 1f, 0.01f, false, skin);
        Slider musicSlider = new Slider(0f, 1f, 0.01f, false, skin);
        Slider sfxSlider = new Slider(0f, 1f, 0.01f, false, skin);

        // Value labels
        Label masterValue = new Label(formatPercent(sfxManager.getMasterVolume()), skin);
        Label musicValue = new Label(formatPercent(musicManager.getMusicVolume()), skin);
        Label sfxValue = new Label(formatPercent(sfxManager.getSfxVolume()), skin);

        // Set initial slider values
        masterSlider.setValue(sfxManager.getMasterVolume());
        musicSlider.setValue(musicManager.getMusicVolume());
        sfxSlider.setValue(sfxManager.getSfxVolume());

        masterSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float v = masterSlider.getValue();
                applyVolumes(v, musicSlider.getValue(), sfxSlider.getValue());
                masterValue.setText(formatPercent(v));
                saveVolumes(v, musicSlider.getValue(), sfxSlider.getValue());
            }
        });

        musicSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float v = musicSlider.getValue();
                applyVolumes(masterSlider.getValue(), v, sfxSlider.getValue());
                musicValue.setText(formatPercent(v));
                saveVolumes(masterSlider.getValue(), v, sfxSlider.getValue());
            }
        });

        sfxSlider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                float v = sfxSlider.getValue();
                applyVolumes(masterSlider.getValue(), musicSlider.getValue(), v);
                sfxValue.setText(formatPercent(v));
                saveVolumes(masterSlider.getValue(), musicSlider.getValue(), v);
            }
        });

        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new SettingsScreen(game, assetManager, previousScreen));
                dispose();
            }
        });

        // Layout
        table.add(title).colspan(3).padBottom(25).row();

        addSliderRow(table, "Master", masterSlider, masterValue);
        addSliderRow(table, "Music", musicSlider, musicValue);
        addSliderRow(table, "SFX", sfxSlider, sfxValue);

        table.row().padTop(25);
        table.add(backButton).colspan(3).width(300).height(80);

        stage.addActor(table);
    }

    /**
     * Builds a slider row for changing the volume via UI.
     *
     * @param table is the table, to which the slider is added.
     * @param label is a label, informing of the type of volume.
     * @param slider is the slider widget itself, to allow changing the volume.
     * @param valueLabel is a label displaying the current value of volume in percentage format.
     */
    private void addSliderRow(Table table, String label, Slider slider, Label valueLabel) {
        table.add(new Label(label, skin)).left().width(120);
        table.add(slider).width(260);
        table.add(valueLabel).left().width(70);
        table.row();
    }

    /**
     * Applies current clamped values of volume to the audio managers.
     *
     * @param master is the value of the current overall volume in the game.
     * @param music is the value of the current music volume.
     * @param sfx is the value of the current sfx volume.
     */
    public static void applyVolumes(float master, float music, float sfx) {
        master = clamp01(master);
        music = clamp01(music);
        sfx = clamp01(sfx);

        Services.sfxManager.setMasterVolume(master);
        Services.sfxManager.setSfxVolume(sfx);

        Services.musicManager.setMasterVolume(master);
        Services.musicManager.setMusicVolume(music);
    }

    /**
     * Saves current volume values in LibGdx preferences, clamps saved volume.
     *
     * @param master is the overall volume of the game to be saved.
     * @param music is the music volume of the game to be saved.
     * @param sfx is the sfx volume of the game to be saved.
     */
    private void saveVolumes(float master, float music, float sfx) {
        prefs.putFloat(KEY_MASTER, clamp01(master));
        prefs.putFloat(KEY_MUSIC, clamp01(music));
        prefs.putFloat(KEY_SFX, clamp01(sfx));
        prefs.flush();
    }

    /**
     * Converts volume into percentages for displaying.
     *
     * @param v is the current volume.
     * @return volume in the format of percentages.
     */
    private static String formatPercent(float v) {
        int pct = Math.round(clamp01(v) * 100f);
        return pct + "%";
    }

    /**
     * A method to keep volume inside the needed range.
     *
     * @param v is the volume to be normalized.
     * @return normalized volume.
     */
    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}