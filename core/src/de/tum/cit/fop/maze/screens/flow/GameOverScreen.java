package de.tum.cit.fop.maze.screens.flow;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.MenuScreen;
import de.tum.cit.fop.maze.save.LeaderboardManager;
import de.tum.cit.fop.maze.save.SaveData;
import de.tum.cit.fop.maze.save.helpers.ScoreEntry;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.screens.screenbuilder.TerminalBackground;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Game Over Screen, shown once the character dies.
 * Is responsible for the game flow after character's death, which includes:
 * - restart the level
 * - return to the menu
 * - display player's score in case of endless mode.
 */
public class GameOverScreen extends AbstractScreen implements TerminalBackground {

    private Skin skin;

    /**Fade in constants*/
    private float fadeAlpha = 1f;
    private final float FADE_SPEED = 0.5f;

    public boolean isEndless;

    SaveData lastSaveData;

    /**
     * A constructor for Game Over Screen.
     *
     * Initializes a skin, game, asset manager, saved data, endless mode flag, achievementUI.
     * Calls a method to create UI.
     *
     * @param game is an instance of the current game.
     * @param assetManager is an instance of an asset manager.
     * @param saveData is the data that was saved previously.
     * @param isEndless is a flag for the current game mode.
     */
    public GameOverScreen(MazeRunnerGame game, AssetManager assetManager, SaveData saveData, boolean isEndless) {
        super(game, assetManager);
        this.isEndless=isEndless;
        lastSaveData = saveData;
        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        createUI();
    }

    /**
     * Called from the constructor.
     * Creates UI for the Game Over Screen.
     * Creates a table to display labels and buttons for further game flow.
     * Displays score in endless mode, allowing to submit it.
     * Sets up terminal-like background
     */
    protected void createUI() {

        Table table = new Table();
        table.setFillParent(true);

        Label title = new Label("Subject Failed.", skin);
        title.setFontScale(2f);
        Label description = new Label("Outcome logged.", skin);
        description.setFontScale(1f);

        title.setColor(new Color(0.85f, 0.9f, 0.95f, 1f));
        description.setColor(new Color(0.85f, 0.9f, 0.95f, 1f));

        TextButton restartBtn = new TextButton("Reinitialize", skin);
        TextButton menuBtn = new TextButton("Exit", skin);

        restartBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new GameScreen(game, assetManager, new SaveData(lastSaveData), false));

            }
        });

        menuBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MenuScreen(game, assetManager));
            }
        });



        table.add(title).padBottom(10).row();
        table.add(description).padBottom(40).row();
        if (lastSaveData.playerData.stats != null && isEndless) {
            int finalScore = lastSaveData.playerData.stats.getScore();
            Label scoreLabel = new Label("Final Score: " + finalScore, skin);
            table.add(scoreLabel).padBottom(5).row();

            Label detailsLabel = new Label("Stages Cleared: " + lastSaveData.playerData.stats.stagesCleared, skin);
            table.add(detailsLabel).padBottom(15).row();

            TextField nameField = new TextField("Player", skin);
            nameField.setMaxLength(16);
            table.add(nameField).width(350).padBottom(10).row();

            TextButton submitBtn = new TextButton("Submit Score", skin);
            submitBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (nameField.getText().trim().isEmpty()) return;

                    LeaderboardManager lb = new LeaderboardManager();
                    lb.addScore(new ScoreEntry(nameField.getText(), lastSaveData.playerData.stats));

                    submitBtn.setDisabled(true);
                    submitBtn.setText("Submitted!");
                }
            });             table.add(submitBtn).width(350).padBottom(30).row();

        }
        if (!isEndless){
            table.add(restartBtn).width(350).pad(10).row();
        }
        table.add(menuBtn).width(350).pad(10);

        terminal(stage);
        stage.addActor(table);

    }

    /**
     * Called every frame.
     * Updates and draws the screen.
     * Animates a fade in animation, once the screen appears.
     *
     * @param delta is the time passed since the last frame (in seconds)
     */
    public void render(float delta){
        super.render(delta);

        fadeAlpha -= delta / FADE_SPEED;
        fadeAlpha = Math.max(0f, fadeAlpha);

        if (fadeAlpha > 0f) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            ShapeRenderer sr = new ShapeRenderer();
            sr.begin(ShapeRenderer.ShapeType.Filled);
            sr.setColor(0f, 0f, 0f, fadeAlpha);
            sr.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            sr.end();
            sr.dispose();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }
    }

    /**
     * Overrides the background method from {@code AbstractScreen}.
     * This screen uses the terminal-like background via {@link TerminalBackground}.
     */
    @Override
    public void background() {

    }
}
