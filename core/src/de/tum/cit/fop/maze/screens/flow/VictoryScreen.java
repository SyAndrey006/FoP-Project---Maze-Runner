package de.tum.cit.fop.maze.screens.flow;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.PlayerStats;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.screens.screenbuilder.TerminalBackground;
import de.tum.cit.fop.maze.screens.flow.story.OutroScreen;
import de.tum.cit.fop.maze.ui.hud.AchievementUI;
import de.tum.cit.fop.maze.achievements.AchievementManager;
import de.tum.cit.fop.maze.utils.GameConfig;
import de.tum.cit.fop.maze.screens.screenbuilder.TypewriterAction;

/**
 * Victory Screen, shown once the player completes all levels.
 * Informs the player of the completion of the game and displays player's data and score.
 * Allows to go the outro screen.
 */
public class VictoryScreen extends AbstractScreen implements TerminalBackground {

    private Skin skin;

    /**Fade in constants*/
    private float fadeAlpha = 1f;
    private final float FADE_SPEED = 1f;

    private AchievementUI aUI;
    private AchievementManager aM;

    private PlayerStats playerStats;

    private boolean canContinue = false;

    /**
     * A constructor for a Victory Screen.
     *
     * Initializes a skin, game, asset manager, achievement manager, player stats.
     * Calls a method to create UI.
     *
     * @param game is an instance of the game.
     * @param assetManager is an instance of the asset manager.
     * @param achievementManager is an instance of an achievement manager.
     * @param playerStats is current stats and data about the player.

     */
    public VictoryScreen(MazeRunnerGame game, AssetManager assetManager, AchievementManager achievementManager, PlayerStats playerStats){
        super(game, assetManager);
        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        aM = achievementManager;
        this.playerStats = playerStats;
        createUI();
    }

    /**
     * Sets up a terminal-like background
     * Creates UI for the Victory Screen.
     * Informs the player of the completion of the game.
     * Displays the data of this player's run and its score.
     * Displays certain achievements if conditions are met.
     * waits a fixed time long enough for the typewriter actions
     */
    protected void createUI() {
        terminal(stage);
        Table table = new Table();
        table.setFillParent(true);

        Label title = new Label("Evaluation Complete.", skin);
        title.setColor(new Color(0.85f, 0.9f, 0.95f, 1f));
        title.setFontScale(2f);

        String playerData =
                "Collected Data:\n\n" +

                        "Stages Cleared: " + (playerStats.stagesCleared+1) + "\n" +
                        "Level: " + playerStats.currentLevel + " / " + playerStats.maxLevel + "\n" +
                        "Health: " + playerStats.currentHealth + " / " + playerStats.maxHealth + "\n" +
                        "Damage Output: " + playerStats.damage + "\n" +
                        "Damage Taken: " + playerStats.damageTaken + "\n" +
                        "Enemies Neutralized: " + playerStats.killCount + "\n" +
                        "Experience: " + playerStats.exp + "\n" +
                        "Upgrade Points: " + playerStats.levelPoints + "\n" +
                        "Coins Collected: " + playerStats.coins + "\n" +
                        "Shield Active: " + (playerStats.hasShield ? "YES" : "NO") + "\n" +
                        "Score Achieved: " + playerStats.getScore() + "\n";

        Label data = new Label(playerData, skin);
        data.setColor(new Color(0.85f, 0.9f, 0.95f, 1f));


        table.add(title).padBottom(20).row();
        table.add(data).padBottom(50).row();

        stage.addActor(table);

        stage.addAction(Actions.sequence(
                Actions.run(() -> title.clearActions()),
                Actions.delay(0.4f),
                Actions.addAction(new TypewriterAction(title, "Evaluation Complete.", 0.05f), title),
                Actions.delay(1.5f),

                Actions.addAction(new TypewriterAction(data, playerData, 0.07f),data),
                Actions.delay(2.5f),

                Actions.run(() ->
                {
                    canContinue = true;
                }
                )));

        boolean gameCompleted = aM.getAchievements().get(5).isUnlocked;

        aUI = new AchievementUI(aM, skin, this.stage.getWidth()/2.5f, this.stage.getHeight()/2.5f);
        aUI.showAchievement(aM.GAME_COMPLETE);
        aM.unlock(aM.GAME_COMPLETE);

        if (playerStats.damageTaken == 0) {
            if (!gameCompleted) {
                stage.addAction(Actions.sequence(
                        Actions.delay(1.5f),
                        Actions.run(() -> {
                            aUI.showAchievement(aM.NO_DAMAGE);
                            aM.unlock(aM.NO_DAMAGE);
                        })
                ));
            } else {
                aUI.showAchievement(aM.NO_DAMAGE);
                aM.unlock(aM.NO_DAMAGE);

            }
        }



        /**
         * Continue on any key or click/tap
        */
        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                tryContinue();
                return true;
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                tryContinue();
                return true;
            }
        });
    }

    /**
     * Checks if the player is allowed to move to the next screen yet.
     * If the player can continue, forwards it to the Outro screen.
     */
    private void tryContinue() {
        if (!canContinue) return;
        game.setScreen(new OutroScreen(game, assetManager));
        dispose();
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
            sr.rect(0, 0,
                    Gdx.graphics.getWidth(),
                    Gdx.graphics.getHeight());
            sr.end();
            sr.dispose();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }
        aUI.render(delta);
    }

    /**
     * Overrides the background method from {@code AbstractScreen}.
     * This screen uses the terminal-like background via {@link TerminalBackground}.
     */
    @Override
    public void background() {

    }
}
