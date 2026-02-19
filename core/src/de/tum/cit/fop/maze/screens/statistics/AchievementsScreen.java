package de.tum.cit.fop.maze.screens.statistics;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.MenuScreen;
import de.tum.cit.fop.maze.save.SaveManager;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.achievements.Achievement;
import de.tum.cit.fop.maze.achievements.AchievementManager;
import de.tum.cit.fop.maze.utils.GameConfig;

import java.util.List;
/**
 * Shows achievements with their icons, names and descriptions.
 */
public class AchievementsScreen extends AbstractScreen {

    private Skin skin;
    private AchievementManager achievementManager;
    private TextureRegion[] icons;
    private static final int ICON_WIDTH = 16;
    private static final int ICON_HEIGHT = 16;


    /**
     * Constructs a new AchievementsScreen.
     *
     * @param game         The main game instance.
     * @param assetManager The asset manager for loading resources.
     */
    public AchievementsScreen(MazeRunnerGame game, AssetManager assetManager) {
        super(game, assetManager);
        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        SaveManager saveManager = new SaveManager(new com.badlogic.gdx.utils.Json());
        this.achievementManager = new AchievementManager(saveManager);

        loadIcons();
        createUI();
    }

    /**
     * Loads the achievement icons from the sprite sheet.
     * Splits the sprite sheet into individual texture regions.
     */
    private void loadIcons() {
        if (!assetManager.isLoaded(GameConfig.FILE_ACHIEVEMENTS)) {
            assetManager.load(GameConfig.FILE_ACHIEVEMENTS, Texture.class);
            assetManager.finishLoading();
        }

        Texture texture = assetManager.get(GameConfig.FILE_ACHIEVEMENTS, Texture.class);
        TextureRegion[][] tmp = TextureRegion.split(texture, ICON_WIDTH, ICON_HEIGHT);

        int rows = tmp.length;
        int cols = tmp[0].length;
        icons = new TextureRegion[rows * cols];
        int index = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                icons[index++] = tmp[i][j];
            }
        }
    }

    /**
     * Creates the UI elements for the achievements screen.
     */
    @Override
    protected void createUI() {
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);
        Label title = new Label("Achievements (Click on them to scroll)", skin);
        title.setFontScale(1.5f);
        root.add(title).padBottom(20).colspan(3).row();
        Table listTable = new Table();
        listTable.top().left();

        List<Achievement> list = achievementManager.getAchievements();
        for (Achievement a : list) {
            addAchievementRow(listTable, a);
        }

        ScrollPane scrollPane = new ScrollPane(listTable, skin);
        root.add(scrollPane).width(1000).height(600).padBottom(20).row();

        TextButton backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new MenuScreen(game, assetManager));
            }
        });
        root.add(backBtn).width(200);
    }

    /**
     * Adds a row for a single achievement to the table.
     *
     * @param table The table to add the row to.
     * @param a     The achievement to display.
     */
    private void addAchievementRow(Table table, Achievement a) {
        TextureRegion iconRegion;
        String nameText;

        if (a.isUnlocked) {
            int idx = Math.min(a.iconIndex, icons.length - 1);
            iconRegion = icons[idx];
            nameText = a.name;
        } else {
            iconRegion = icons[0];
            nameText = "Locked";

        }

        Image icon = new Image(new TextureRegionDrawable(iconRegion));
        Label nameLabel = new Label(nameText, skin);
        Label descLabel = new Label(a.description, skin);
        descLabel.setFontScale(0.8f);
        descLabel.setColor(0.7f, 0.7f, 0.7f, 1f);

        table.add(icon).size(60, 60).padRight(10).top();

        Table textTable = new Table();
        textTable.left();
        textTable.add(nameLabel).left().row();
        textTable.add(descLabel).left();

        table.add(textTable).left().expandX().fillX();
        table.row().padBottom(20).left();
    }
}