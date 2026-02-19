package de.tum.cit.fop.maze.ui.pause;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.screens.settings.SettingsScreen;
import de.tum.cit.fop.maze.screens.upgrades.Shop;
import de.tum.cit.fop.maze.screens.upgrades.SkillTree;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Pause menu overlay.
 * Opened from {@link GameScreen} by pressing esc.
 * Provides actions such as save/load, settings, and returning to the main menu.
 * Allows access to {@link SkillTree} and {@link Shop} which are crucial for character progression.
 */
public class PauseMenu {
    private final Stage stage;
    private final Table root;
    private Table choice;
    private Image dim;

    private TextButton btnContinueCampaign;
    private TextButton btnContinueSurvival;

    private float width;
    private float height;

    private boolean autosave;

    private Screen thisScreen;

    /**
     * Constructor for the pause menu.
     *
     * Creates UI: displays text, buttons, dims the background.
     * Loads autosave status.
     * Allows to:
     * - continue playing.
     * - go to the skill tree (adaptation)
     * - go to the shop (supplies).
     * - save the game.
     * - load a game.
     * - go to settings.
     * - go to the {@link de.tum.cit.fop.maze.MenuScreen}.
     *
     * @param skin is a skin to be used for UI.
     * @param worldWidth is the width of the UI.
     * @param worldHeight is the height of the UI.
     * @param game is an instance of the game.
     * @param screen is the current {@link GameScreen}.
     */
    public PauseMenu(Skin skin, float worldWidth, float worldHeight, MazeRunnerGame game, GameScreen screen){

        stage = new Stage(new ExtendViewport(worldWidth, worldHeight));

        root = new Table();
        root.setFillParent(true);

        dim = new Image(skin.newDrawable("white", Color.BLACK));
        dim.getColor().a = 0.6f;
        dim.setFillParent(true);

        width = 300;
        height = 50;

        if(Gdx.files.local(GameConfig.AUTOSAVE_INFORMATION).exists()){
            autosave = Boolean.parseBoolean(Gdx.files.local(GameConfig.AUTOSAVE_INFORMATION).readString());
        }else{
            autosave = true;
        }

        thisScreen = screen;


        Window window = new Window("", skin);
        window.setMovable(false);
        window.defaults().pad(5);

        Label text = new Label("Evaluation Paused", skin);
        TextButton btnContinue = new TextButton("Continue", skin);
        TextButton btnSave = new TextButton("Save Trial", skin);
        TextButton btnLoad = new TextButton("Load Trial", skin);
        TextButton btnMenu = new TextButton("Main Menu", skin);
        TextButton btnSkills = new TextButton("Adaptation", skin);
        TextButton btnShop = new TextButton("Supplies", skin);
        TextButton btnSettings = new TextButton("Settings", skin);

        btnContinue.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                screen.setPaused(false);
            }
        });

        //go back to menu button
        btnMenu.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                screen.setPaused(false);
                if(autosave) {
                    screen.saveGame(); //autosave
                    Gdx.app.log("PauseMenu", "Autosave before exiting to menu.");
                }
                game.goToMenu();
            }
        });

        // save
        btnSave.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                screen.saveGame();
            }
        });

        //load
        btnLoad.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                refreshLoadButtons();
                setLoadMenuVisible(true);
            }
        });

        btnSkills.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                game.setScreen(new SkillTree(game, game.getAssetManager(), thisScreen, screen.getPlayer()));
            }
        });

        btnShop.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                game.setScreen(new Shop(game, game.getAssetManager(), thisScreen, screen.getPlayer()));
            }
        });

        btnSettings.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                game.setScreen(new SettingsScreen(game, game.getAssetManager(), thisScreen));
            }
        });

        window.add(text).row();
        window.add(btnContinue).width(width).height(height).fillX().row();
        window.add(btnSkills).width(width).height(height).fillX().row();
        window.add(btnShop).width(width).height(height).fillX().row();
        window.add(btnSave).width(width).height(height).fillX().row();
        window.add(btnLoad).width(width).height(height).fillX().row();
        window.add(btnSettings).width(width).height(height).fillX().row();
        window.add(btnMenu).width(width).height(height).fillX().row();


        window.pack();
        root.center();
        root.add(window);

        createLoadMenu(screen, skin);

        stage.addActor(dim);
        stage.addActor(root);
        stage.addActor(choice);
    }

    /**
     * Makes the UI layout visible/invisible.
     * Loads/sets current autosave status.
     *
     * @param visible is the flag determining the current visibility status.
     */
    public void setVisible(boolean visible){
        if (visible) {
            if(Gdx.files.local(GameConfig.AUTOSAVE_INFORMATION).exists()){
                autosave = Boolean.parseBoolean(Gdx.files.local(GameConfig.AUTOSAVE_INFORMATION).readString().trim());
            } else {
                autosave = true;
            }
        }

        root.setVisible(visible);
        root.setTouchable(visible ? Touchable.enabled : Touchable.disabled);
        dim.setVisible(visible);
        dim.setTouchable(visible ? Touchable.enabled : Touchable.disabled);
        if (!visible) {
            setLoadMenuVisible(false);
        }
    }

    /**
     * Creates a window for load menu.
     * Allows player to choose what exactly to load through buttons:
     * - survival save.
     * - campaign save.
     *
     * @param screen is the current game screen.
     * @param skin is the skin to be used for UI.
     */
    private void createLoadMenu(GameScreen screen, Skin skin) {
        choice = new Table();
        choice.setFillParent(true);

        Window window = new Window("", skin);
        window.setMovable(false);
        window.defaults().pad(10);

        Label title = new Label("Load Game", skin);
        window.add(title).padBottom(10).row();

        btnContinueCampaign = new TextButton("Campaign", skin);
        btnContinueSurvival = new TextButton("Survival", skin);
        TextButton btnBack = new TextButton("Back", skin);

        boolean saveCampaignExists = Gdx.files.local(GameConfig.WORLD_SAVE_FILE).exists();
        if (!saveCampaignExists) {
            btnContinueCampaign.setDisabled(true);
            btnContinueCampaign.setTouchable(Touchable.disabled);
        }

        boolean saveSurvivalExists = Gdx.files.local(GameConfig.SURVIVAL_WORLD_SAVE_FILE).exists();
        if (!saveSurvivalExists) {
            btnContinueSurvival.setDisabled(true);
            btnContinueSurvival.setTouchable(Touchable.disabled);
        }

        btnContinueCampaign.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                screen.loadGame(GameConfig.WORLD_SAVE_FILE);
                screen.setPaused(false);
            }
        });

        btnContinueSurvival.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                screen.loadGame(GameConfig.SURVIVAL_WORLD_SAVE_FILE);
                screen.setPaused(false);
            }
        });

        btnBack.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                setLoadMenuVisible(false);
            }
        });

        window.add(btnContinueCampaign).width(width).height(height).fillX().row();
        window.add(btnContinueSurvival).width(width).height(height).fillX().row();
        window.add(btnBack).width(width).height(height).fillX().row();
        window.pack();

        choice.center();
        choice.add(window);

        choice.setVisible(false);
    }

    /**
     * Sets visibility for load menu.
     * @param visible a flag that represents if the load menu is visible.
     */
    private void setLoadMenuVisible(boolean visible) {
        choice.setVisible(visible);
        choice.setTouchable(visible ? Touchable.enabled : Touchable.disabled);

        root.setTouchable(visible ? Touchable.disabled : Touchable.enabled);
    }

    /**
     * Updates the interactive state of the load game buttons by checking if files exists.
     */
    private void refreshLoadButtons() {
        boolean saveCampaignExists = Gdx.files.local(GameConfig.WORLD_SAVE_FILE).exists();
        btnContinueCampaign.setDisabled(!saveCampaignExists);
        if (!saveCampaignExists) {
            btnContinueCampaign.setTouchable(Touchable.disabled);
        }
        else{
            btnContinueCampaign.setTouchable(Touchable.enabled);
        }

        boolean saveSurvivalExists = Gdx.files.local(GameConfig.SURVIVAL_WORLD_SAVE_FILE).exists();
        btnContinueSurvival.setDisabled(!saveSurvivalExists);
        if (!saveSurvivalExists) {
            btnContinueSurvival.setTouchable(Touchable.disabled);
        }
        else{
            btnContinueSurvival.setTouchable(Touchable.enabled);
        }
    }

    /**
     * Updates the stage and draws.
     * @param delta is the time passed since the last frame.
     */
    public void render(float delta){
        stage.act(delta);
        stage.draw();
    }

    /**
     * responsible for resizing the viewport according to the current window size.
     * @param width is the current width of the window.
     * @param height is the current height of the window.
     */
    public void resize(int width, int height){
        stage.getViewport().update(width, height, true);
    }

    /**
     * @return the current stage.
     */
    public Stage getStage() {return stage;}

    /**
     * free up resources by disposing the stage.
     */
    public void dispose() {stage.dispose();}



}
