package de.tum.cit.fop.maze.screens.screenbuilder;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import de.tum.cit.fop.maze.ui.hud.Hud;
import de.tum.cit.fop.maze.utils.GameConfig;

import static de.tum.cit.fop.maze.utils.Services.assetManager;

/**
 * An interface for drawing a specific terminal-like background in a screen
 */
public interface TerminalBackground {

    /**
     * A method to draw a terminal-like background for a screen.
     * Creates a standard image background for the screen:
     * 1. Takes an image from assets and draws it to fill the screen
     * 2. A dim transparent black screen is put on top to improve UI readability and contrast
     * 3. A vignette is created based on a method from Hud and drawn
     *
     * Has to be called right after the creation of the stage before anything else is added, so that the image stays at the bottom
     *
     * @param stage is a stage where the image is drawn
     */
    default void terminal(Stage stage){
        Texture bgTex = new Texture(Gdx.files.internal("ui/background/Terminal.png"));
        Image bgImg = new Image(new TextureRegionDrawable(new TextureRegion(bgTex)));

        bgImg.setSize(stage.getViewport().getWorldWidth(), stage.getViewport().getWorldHeight());
        bgImg.setFillParent(true);

        stage.addActor(bgImg);

        Image bgDim = new Image(assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class).newDrawable("white", Color.BLACK));
        bgDim.getColor().a = 0.3f;
        bgDim.setFillParent(true);
        stage.addActor(bgDim);

        Texture bgTextureVignette = Hud.makeVignette(512, 0.45f, 0.9f, 0.7f);
        Image bgVignette = new Image(bgTextureVignette);
        bgVignette.setFillParent(true);
        bgVignette.setColor(Color.BLACK);
        stage.addActor(bgVignette);
    }

}
