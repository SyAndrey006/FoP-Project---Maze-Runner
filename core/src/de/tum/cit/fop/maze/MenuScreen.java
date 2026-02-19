package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.fop.maze.screens.statistics.AchievementsScreen;

import de.tum.cit.fop.maze.screens.flow.story.IntroScreen;
import de.tum.cit.fop.maze.screens.statistics.LeaderboardScreen;
import de.tum.cit.fop.maze.screens.settings.SettingsScreen;
import de.tum.cit.fop.maze.ui.hud.Hud;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * The MenuScreen class is responsible for displaying the main menu of the game.
 * It extends the LibGDX Screen class and sets up the UI components for the menu.
 */
public class MenuScreen implements Screen {
    private SpriteBatch spriteBatch;

    private AssetManager assetManager;

    private final Stage stage;

    // UI Skin
    private Skin skin;

    boolean loadGame = true;

    private Table choice;
    private Label modeName;
    private Image dim;

    private boolean isSurvivalMode = false;

    private Image bgDim;
    private Texture bgTextureVignette;
    private Image bgVignette;

    Screen thisScreen;
    /**
     * Constructor for MenuScreen. Sets up the camera, viewport, stage, and UI elements.
     * Provides navigation actions such as starting the game, opening the leaderboard,
     * viewing achievements, opening settings, and exiting.
     *
     * @param game the main game instance used for screen changes and shared resources
     * @param assetManager the asset manager used to load/retrieve menu assets
     */
    public MenuScreen(MazeRunnerGame game, AssetManager assetManager) {
        this.assetManager = assetManager;
        loadAssets();
        var camera = new OrthographicCamera();

        thisScreen = this;

        camera.zoom = 1f; // Set camera zoom for a closer view

        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class); // Load UI skin

        Viewport viewport = new ExtendViewport(GameConfig.UI_W, GameConfig.UI_H, camera);
        spriteBatch = new SpriteBatch();
        stage = new Stage(viewport, spriteBatch);

        //background
        Texture bgTex = new Texture(Gdx.files.internal("ui/background/bg9.png"));
        Image bgImg = new Image(new TextureRegionDrawable(new TextureRegion(bgTex)));

        // Make it cover the viewport and center it:
        bgImg.setSize(stage.getViewport().getWorldWidth(), stage.getViewport().getWorldHeight());
        bgImg.setFillParent(true);

        // Add first so it is drawn behind other actors:
        stage.addActor(bgImg);

        //Dim the background
        bgDim = new Image(skin.newDrawable("white", Color.BLACK));
        bgDim.getColor().a = 0.65f;
        bgDim.setFillParent(true);
        stage.addActor(bgDim);

        //Background vignette
        bgTextureVignette = Hud.makeVignette(512, 0.45f, 0.9f, 0.7f);
        bgVignette = new Image(bgTextureVignette);
        bgVignette.setFillParent(true);
        bgVignette.setColor(Color.BLACK);
        stage.addActor(bgVignette);
        //End background

        choice = new Table();
        choice.setFillParent(true);

        dim = new Image(skin.newDrawable("white", Color.BLACK));
        dim.getColor().a = 0.6f;
        dim.setFillParent(true);

        setVisible(false);

        Table table = new Table(); // Create a table for layout
        table.setFillParent(true);
        stage.addActor(table); // Add the table to the stage

        // Add a label as a title
        Label titleLabel = new Label("Subject 33", skin, "title");
        titleLabel.setColor(0.3f, 0.9f, 0.85f, 1f);
        table.add(titleLabel).padBottom(80).row();

        // Create a label as a title for campaign and survival mode
        modeName = new Label("", skin, "title");
        modeName.setFontScale(0.5f);
        modeName.setColor(0.3f, 0.9f, 0.85f, 1f);

        // Create and add a button to go to the game screen
        TextButton campaignButton = new TextButton("Campaign", skin);
        TextButton survivalButton = new TextButton("Survival Mode", skin);
        TextButton achBtn = new TextButton("Achievements", skin);
        TextButton settingsButton = new TextButton("Settings", skin);
        TextButton exitButton = new TextButton("Exit", skin);


        campaignButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                isSurvivalMode = false;
                modeName.setText("Campaign");
                chooseGame(game, assetManager);
            }
        });

        survivalButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                isSurvivalMode = true;
                modeName.setText("Survival Mode");
                chooseGame(game, assetManager);
            }
        });

        achBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new AchievementsScreen(game, assetManager));
            }
        });

        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new SettingsScreen(game, assetManager, thisScreen));
            }
        });

        exitButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });

        table.add(campaignButton).width(400).height(100).row();
        table.add(survivalButton).width(400).height(100).padTop(20).row();
        table.add(achBtn).width(400).height(100).padTop(20).row();
        table.add(settingsButton).width(400).height(100).padTop(20).row();
        table.add(exitButton).width(400).height(100).padTop(20).row();

        stage.addActor(dim);
        stage.addActor(choice);
    }


    /**
     * creates a window for choosing between starting a new game or continuing an already existing game for both the campaign and survival.
     *
     * @param game is an instance of the game.
     * @param assetManager is an instance of the asset manager.
     */
    public void chooseGame(MazeRunnerGame game, AssetManager assetManager){
        choice.clearChildren();

        Window window = new Window("", skin);
        window.add(modeName).padBottom(20).row();
        window.setMovable(false);
        window.defaults().pad(10);

        TextButton btnNewGame = new TextButton("New Game", skin);
        TextButton btnContinue = new TextButton("Continue", skin);
        TextButton btnLeaderboard = new TextButton("Leaderboard ", skin);
        TextButton btnBack = new TextButton("Back", skin);

        boolean saveExists = false;
        if (!isSurvivalMode) {
            saveExists = Gdx.files.local(GameConfig.WORLD_SAVE_FILE).exists();
        }
        else{
            saveExists = Gdx.files.local(GameConfig.SURVIVAL_WORLD_SAVE_FILE).exists();
        }

        if (!saveExists) {
            btnContinue.setDisabled(true);
            btnContinue.setTouchable(Touchable.disabled);
        }

        btnNewGame.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                if(!isSurvivalMode){
                    game.setScreen(new IntroScreen(game, assetManager));
                }else {
                    game.setScreen(new GameScreen(game, assetManager, null, isSurvivalMode));
                }
            }
        });

        btnContinue.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                game.setScreen(new GameScreen(game, assetManager, true, isSurvivalMode));
            }
        });
        if (isSurvivalMode) {
            btnLeaderboard.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent changeEvent, Actor actor) {
                    game.setScreen(new LeaderboardScreen(game, assetManager));
                }
            });
        }
        btnBack.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                setVisible(false);
            }
        });

        window.add(btnNewGame).fillX().row();
        window.add(btnContinue).fillX().row();
        if (isSurvivalMode) {
            window.add(btnLeaderboard).fillX().row();
        }
        window.add(btnBack).fillX().row();
        window.pack();

        choice.center();
        choice.add(window);
        setVisible(true);
    }

    /**
     * shows or hides the choice window for choosing between start a new game and continue the old game.
     * Dims the background for better experience.
     *
     * @param visible flag showing whether the choice window is visible.
     */
    public void setVisible(boolean visible){
        choice.setVisible(visible);
        choice.setTouchable(visible ? Touchable.enabled : Touchable.disabled);
        dim.setVisible(visible);
        dim.setTouchable(visible ? Touchable.enabled : Touchable.disabled);
    }

    /**
     * Every call clears the screen, updates the stage and draws the stage.
     *
     * @param delta time passed since the last frame.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); // Clear the screen
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f)); // Update the stage
        stage.draw(); // Draw the stage
    }

    /**
     * When the window is resized, updates the stage viewport.
     *
     * @param width new width of the viewport.
     * @param height new height of the viewport.
     */
    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true); // Update the stage viewport on resize
    }

    /**
     * Frees up resources when the screen is not needed by disposing the stage and the sprite batch.
     * Gives up control.
     */
    @Override
    public void dispose() {
        // Dispose of the stage when screen is disposed
        // reset input processor so that menu events aren't processed in game.
        Gdx.input.setInputProcessor(null);

        stage.dispose();

        assetManager.unload(GameConfig.CRAFTACULAR_UI_JSON);

        spriteBatch.dispose();
    }

    /**
     * Receives input when the screen becomes active
     */
    @Override
    public void show() {
        // Set the input processor so the stage can receive input events
        Gdx.input.setInputProcessor(stage);
    }

    /**
     * Loads assets into asset manager
     */
    private void loadAssets() {
        assetManager.load(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        assetManager.finishLoading();
    }

    /** The following methods are part of the Screen interface but are not used in this screen.*/
    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }
}
