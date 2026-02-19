package de.tum.cit.fop.maze.screens.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.MenuScreen;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * A screen for settings.
 * Allows to go to other screens which are responsible for specific settings.
 * Allows to change if the game does autosaves when leaving to the menu.
 * Allows to return to the calling screen.
 */
public class SettingsScreen extends AbstractScreen {

    private Skin skin;

    private TextButton remapKeysBtn, backBtn, autosaveBtn, soundBtn;

    private boolean autosave;

    private Screen oldScreen;
    private SettingsScreen thisScreen;

    /**
     * A constructor for this screen.
     * Initializes the game, asset manager, old screen, skin.
     * Fetches current autosave status flag from the file.
     * Calls a method to create UI for this screen.
     *
     * @param game is an instance of the game.
     * @param assetManager is an instance of the asset manager.
     * @param oldScreen is an instance of an old screen. The screen to return to, once the settings are set up by the player.
     */
    public SettingsScreen(MazeRunnerGame game, AssetManager assetManager, Screen oldScreen) {
        super(game, assetManager);
        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);

        if(Gdx.files.local(GameConfig.AUTOSAVE_INFORMATION).exists()){
            autosave = Boolean.parseBoolean(Gdx.files.local(GameConfig.AUTOSAVE_INFORMATION).readString().trim());
        }else {
            autosave = true;
        }

        this.oldScreen = oldScreen;
        thisScreen = this;

        createUI();

    }

    /**
     * Creates UI for the settings: creates a table and fills it with buttons.
     * Is responsible for further game flow, allowing the player to further change the settings:
     * - can forward to {@link RemapKeys}.
     * - can forward to {@link SoundScreen}.
     * - can forward to the calling screen.
     * Allows to switch the autosave flag.
     * Called from either {@link MenuScreen} or {@link de.tum.cit.fop.maze.ui.pause.PauseMenu}.
     */
    @Override
    protected void createUI() {
        Table table = new Table();
        table.setFillParent(true);
        table.defaults().pad(5);

        Label title = new Label("Settings", skin);
        title.setFontScale(1.5f);


        remapKeysBtn = new TextButton("Remap Keys", skin);
        remapKeysBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                game.setScreen(new RemapKeys(game, assetManager, oldScreen));
                dispose();
            }
        });

        soundBtn = new TextButton("Sound", skin);
        soundBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                game.setScreen(new SoundScreen(game, assetManager, oldScreen));
            }
        });

        autosaveBtn = new TextButton("", skin);

        if(autosave){
            autosaveBtn.setText("Autosave: On");
        }else{
            autosaveBtn.setText("Autosave: Off");
        }

        autosaveBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                if(autosave){
                    autosave = false;
                    autosaveBtn.setText("Autosave: Off");
                }else{
                    autosave = true;
                    autosaveBtn.setText("Autosave: On");
                }
                save();
            }
        });


        backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (oldScreen != null && oldScreen instanceof GameScreen) {
                    game.setScreen(oldScreen);
                    ((GameScreen) oldScreen).setPaused(true);
                } else {
                    game.setScreen(new MenuScreen(game, assetManager));
                }
                dispose();
            }
        });




        table.add(remapKeysBtn).row();
        table.add(soundBtn).row();
        table.add(autosaveBtn).row();
        table.add(backBtn);

        stage.addActor(table);

    }

    /**
     * Saves current autosave status flag to the file.
     */
    public void save() {
            Gdx.files.local(GameConfig.AUTOSAVE_INFORMATION).writeString(autosave + "", false);
    }

}