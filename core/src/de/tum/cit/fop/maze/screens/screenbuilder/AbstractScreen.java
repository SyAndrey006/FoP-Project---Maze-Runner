package de.tum.cit.fop.maze.screens.screenbuilder;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.ui.hud.Hud;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Base class for most screens in the game.
 * Provides common UI setup and access to the game and asset manager.
 * Creates a default background {@link #background()}.
 */
public abstract class AbstractScreen implements Screen {
    protected final MazeRunnerGame game;
    protected final AssetManager assetManager;
    protected final Stage stage;

    /**
     * Parent constructor for other screens.
     * Initiates the game instance, asset manager, viewport and stage.
     * Creates a camera for the viewport and adds the default background.
     * Creates a background.
     *
     * @param game - passes an instance of the current game
     * @param assetManager - passes an instance of an asset manager
     */
    protected AbstractScreen(MazeRunnerGame game, AssetManager assetManager) {
        this.game = game;
        this.assetManager = assetManager;
        var camera = new OrthographicCamera();

        camera.zoom = 1f; // Set camera zoom for a closer view

        Viewport viewport = new ExtendViewport(GameConfig.UI_W, GameConfig.UI_H, camera);
        stage = new Stage(viewport);
        background();
    }

    /**
     * Implemented by each screen to create its UI.
     * Called from a Constructor of the screen.
     */
    protected abstract void createUI();

    /**
     * Called when this screen becomes the current screen.
     * Sets the input processor to this screen's stage.
     */
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }


    /**
     * Called every frame.
     * Is responsible for displaying and updating the screen
     *
     * @param delta is the time passed since the last frame (in seconds)
     */
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    /**
     * Is responsible for resizing the viewport based on the current window size.
     *
     * @param width - current window width
     * @param height - current window height
     */
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }



    /**
     * Called when the application is paused.
     * No special handling is required for this screen.
     */
    @Override
    public void pause(){

    }

    /**
     * Called when the application is resumed after being paused.
     * No special handling is required for this screen.
     */
    @Override
    public void resume(){

    }

    /**
     * Called when this screen is no longer the current screen.
     * No special handling is required for this screen.
     */
    @Override
    public void hide(){

    }

    /**
     * Disposes screen resources owned by this screen.
     * Called when the screen is not needed anymore.
     */
    public void dispose() {
        stage.dispose();
    }


    /**
     * Creates a standard image background for the screen:
     * 1. Takes an image from assets and draws it to fill the screen
     * 2. A dim transparent black screen is put on top to improve UI readability and contrast
     * 3. A vignette is created based on a method from Hud and drawn
     *
     * Has to be called right after the creation of the stage before anything else is added, so that the image stays at the bottom
     */
    public void background(){
        Texture bgTex = new Texture(Gdx.files.internal("ui/background/bg9.png"));
        Image bgImg = new Image(new TextureRegionDrawable(new TextureRegion(bgTex)));

        bgImg.setSize(stage.getViewport().getWorldWidth(), stage.getViewport().getWorldHeight());
        bgImg.setFillParent(true);

        stage.addActor(bgImg);

        Image bgDim = new Image(assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class).newDrawable("white", Color.BLACK));
        bgDim.getColor().a = 0.7f;
        bgDim.setFillParent(true);
        stage.addActor(bgDim);

        Texture bgTextureVignette = Hud.makeVignette(512, 0.45f, 0.9f, 0.7f);
        Image bgVignette = new Image(bgTextureVignette);
        bgVignette.setFillParent(true);
        bgVignette.setColor(Color.BLACK);
        stage.addActor(bgVignette);
    }


}
