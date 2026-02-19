package de.tum.cit.fop.maze.screens.statistics;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.MenuScreen;
import de.tum.cit.fop.maze.save.LeaderboardManager;
import de.tum.cit.fop.maze.save.helpers.ScoreEntry;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * A screen that displays the high scores leaderboard.
 * It also shows the rank, player name, and score for top players.
 */
public class LeaderboardScreen extends AbstractScreen {
    private final LeaderboardManager leaderboardManager;
    private final Skin skin;

    /**
     * Constructs a new LeaderboardScreen.
     *
     * @param game         The main game instance.
     * @param assetManager The asset manager for loading resources.
     */
    public LeaderboardScreen(MazeRunnerGame game, AssetManager assetManager) {
        super(game, assetManager);
        this.skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        this.leaderboardManager = new LeaderboardManager();
        createUI();
    }

    /**
     * Creates the UI elements for the leaderboard screen.
     */
    @Override
    protected void createUI() {
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Label title = new Label("High Scores", skin);
        title.setFontScale(1.5f);
        root.add(title).padBottom(20).colspan(3).row();

        root.add(new Label("Rank", skin)).pad(10);
        root.add(new Label("Name", skin)).pad(10);
        root.add(new Label("Score", skin)).pad(10).row();

        int rank = 1;
        for (ScoreEntry entry : leaderboardManager.getScores()) {
            root.add(new Label(rank + ".", skin)).pad(5);
            root.add(new Label(entry.getPlayerName(), skin)).pad(5);
            root.add(new Label(String.valueOf(entry.getScore()), skin)).pad(5).row();
            rank++;
        }

        if (leaderboardManager.getScores().isEmpty()) {
            root.add(new Label("No scores yet!", skin)).colspan(4).pad(20).row();
        }

        TextButton backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MenuScreen(game, assetManager));
            }
        });
        root.add(backBtn).colspan(4).padTop(20).width(200).row();
    }
}