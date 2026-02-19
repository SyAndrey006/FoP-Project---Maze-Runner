package de.tum.cit.fop.maze.screens.flow.story;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.assets.AssetManager;

import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.MenuScreen;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.screens.screenbuilder.TerminalBackground;
import de.tum.cit.fop.maze.utils.GameConfig;
import de.tum.cit.fop.maze.screens.screenbuilder.TypewriterAction;
import de.tum.cit.fop.maze.screens.flow.VictoryScreen;

/**
 * An Outro Screen, shown before the player starts a new run in campaign mode.
 * Serves a narrative purpose by delivering an open ending.
 * Forwards player to the {@link MenuScreen}.
 * Called from {@link VictoryScreen}.
 */
public class OutroScreen extends AbstractScreen implements TerminalBackground {

    private Skin skin;

    private Label l1, l2;
    private boolean canExit = false;

    /**
     * A constructor for this screen
     * Initializes a game, asset manager, skin.
     * Calls a method to create UI for this screen.
     *
     * @param game is an instance of the current game.
     * @param assetManager is an instance of an asset manager.
     */
    public OutroScreen(MazeRunnerGame game, AssetManager assetManager) {
        super(game, assetManager);
        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        createUI();
    }

    /**
     * Sets up a terminal-like background.
     * Creates UI for this screen.
     * Creates labels and uses actions to reveal the text based on the passed time.
     * Listens for input to forward player to {@link MenuScreen}.
     */
    @Override
    protected void createUI() {
        terminal(stage);

        Table root = new Table();
        root.setFillParent(true);
        root.left().top().pad(40);
        stage.addActor(root);

        l1 = new Label("", skin);
        l2 = new Label("", skin);
        l1.setColor(new Color(0.85f, 0.9f, 0.95f, 1f));
        l2.setColor(new Color(0.85f, 0.9f, 0.95f, 1f));

        l1.setFontScale(2f);
        l2.setFontScale(2f);

        root.add(l1).left().padLeft(200).padTop(200).row();
        root.add(l2).left().padLeft(200).padTop(10).row();

        /**
         * Timed reveal of text.
         */
        stage.addAction(Actions.sequence(
                Actions.run(() -> {
                    l1.clearActions();
                    l2.clearActions();
                }),
                Actions.delay(0.4f),

                Actions.addAction(new TypewriterAction(l1, "Wake up.", 0.06f), l1),
                Actions.delay(1.6f),

                Actions.addAction(new TypewriterAction(l2, "You are scheduled for another evaluation.", 0.05f), l2),
                Actions.delay(2.5f),

                Actions.run(() -> canExit = true)
        ));

        /**
         * Continue on any key or click/tap.
         */
        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                tryExit();
                return true;
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                tryExit();
                return true;
            }
        });
    }

    /**
     * Checks if the player is allowed to move to the next screen yet.
     * If the player can continue, forwards it to {@link MenuScreen}.
     */
    private void tryExit() {
        if (!canExit) return;
        game.setScreen(new MenuScreen(game, assetManager));
        dispose();
    }

    /**
     * Overrides the background method from {@code AbstractScreen}.
     * This screen uses the terminal-like background via {@link TerminalBackground}.
     */
    @Override
    public void background() {
    }
}