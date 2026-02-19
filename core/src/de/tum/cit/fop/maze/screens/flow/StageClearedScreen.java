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
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.screens.screenbuilder.TerminalBackground;
import de.tum.cit.fop.maze.ui.hud.AchievementUI;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Stage Cleared Screen, shown after the player completes any level except the final one.
 * Is responsible for displaying UI after a win and controlling the further game flow:
 * - returning to the Menu.
 * - continuing with the next level.
 */
public class StageClearedScreen extends AbstractScreen implements TerminalBackground {

    private Skin skin;
    private final GameScreen gameScreen;

    /**Fade in constants*/
    private float fadeAlpha = 1f;
    private final float FADE_SPEED = 1f;

    private AchievementUI aUI;

    /**
     * A constructor for Stage Cleared Screen.
     *
     * Initializes a game instance, asset manager, current game screen, skin, achievement manager.
     * Calls a method to create UI.
     *
     * @param game is an instance of the game.
     * @param assetManager is an instance of the asset manager.
     * @param gameScreen is the current game screen.
     */
    public StageClearedScreen(MazeRunnerGame game, AssetManager assetManager, GameScreen gameScreen){
        super(game, assetManager);
        this.gameScreen = gameScreen;
        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        aUI = new AchievementUI(gameScreen.getAchievementManager(), skin, this.stage.getWidth()/2.5f, this.stage.getHeight()/2.5f);

        createUI();
    }

    /**
     * Called from the constructor.
     * Creates UI for the Stage Cleared Screen.
     * Creates a table to display labels and buttons for further game flow:
     * - Allows to return to Menu.
     * - Allows to proceed with the next level.
     * Shows specific achievements when conditions are met.
     * Sets up terminal-like background.
     */
    protected void createUI() {
        terminal(stage);
        Table table = new Table();
        table.setFillParent(true);

        Label title = new Label("STAGE " + gameScreen.getPlayer().getPlayerStats().stagesCleared + " CLEARED", skin);
        Label evaluation = new Label("", skin);
        title.setColor(new Color(0.85f, 0.9f, 0.95f, 1f));
        evaluation.setColor(new Color(0.85f, 0.9f, 0.95f, 1f));
        if(gameScreen.getPlayer().getPlayerStats().stagesCleared == 1 && !gameScreen.isSurvivalMode()){
            aUI.showAchievement(gameScreen.getAchievementManager().LEVEL_1_COMPLETE);
            gameScreen.getAchievementManager().unlock(gameScreen.getAchievementManager().LEVEL_1_COMPLETE);
        }

        title.setFontScale(2f);

        if (!gameScreen.isSurvivalMode()) evaluation.setText(line(gameScreen.getPlayer().getPlayerStats().stagesCleared));


        TextButton nextStageBtn = new TextButton("Proceed", skin);
        TextButton menuBtn = new TextButton("Exit", skin);

        nextStageBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Placeholder for future level system
                game.setScreen(gameScreen);
                dispose();
            }
        });


        menuBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                gameScreen.saveGame();

                gameScreen.dispose();
                game.setScreen(new MenuScreen(game, assetManager));
                dispose();
            }
        });

        table.add(title).padBottom(10).row();
        table.add(evaluation).padBottom(40).row();
        table.add(nextStageBtn).width(220).pad(10).row();
        table.add(menuBtn).width(220).pad(10);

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
        aUI.render(delta);
    }

    /**
     * Generates a random line based on the current level.
     *
     * @param stage is the number of the current level.
     * @return a string to display in a label.
     */
    public String line(int stage){
        int random = (int)(Math.random()*3) + 1;
        return switch (stage){
            case 1 -> switch (random){
                case 1 -> "Performance Recorded.";
                case 2 -> "Initialization successful.";
                case 3 -> "Stage parameters met.";
                default -> "";
            };
            case 2 -> switch (random){
                case 1 -> "Performance adequate.";
                case 2 -> "Response within expected range.";
                case 3 -> "Execution satisfactory.";
                default -> "";
            };
            case 4 -> switch (random){
                case 1 -> "Deviation acceptable.";
                case 2 -> "Irregular response detected.";
                case 3 -> "Outcome inconclusive.";
                default -> "";
            };
            default -> "";
        };
    }

    /**
     * Overrides the background method from {@code AbstractScreen}.
     * This screen uses the terminal-like background via {@link TerminalBackground}.
     */
    @Override
    public void background() {

    }
}
