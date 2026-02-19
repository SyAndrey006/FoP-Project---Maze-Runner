package de.tum.cit.fop.maze.ui.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import de.tum.cit.fop.maze.achievements.Achievement;
import de.tum.cit.fop.maze.achievements.AchievementManager;

/**
 * A class aimed to display achievements once they are received.
 * Builds a popup overlay stage.
 * Finds needed achievement by its id.
 * Animates the achievement appearance on teh screen.
 */
public class AchievementUI {

    private Stage popup;
    private AchievementManager achievementManager;

    private final Table root;
    private final Table toastBox;
    private final Table border;

    private Texture pixel; // dispose later

    private final Label headerLabel;
    private final Label nameLabel;
    private final Label descLabel;

    Color ACCENT = new Color(0.3f, 0.9f, 0.85f, 1f);
    Color TEXT = Color.WHITE;
    Color MUTED = new Color(0.7f, 0.85f, 0.9f, 1f);

    /**
     * Constructor for AchievementUI.
     * Builds a popup overlay stage for achievements:
     * Creates a table, styles it, fills it with labels.
     *
     * @param achievementManager is an instance of an achievement manager.
     * @param skin is a skin for UI.
     * @param worldWidth is a viewport width for the popup stage
     * @param worldHeight is a viewport height for the popup stage.
     */
    public AchievementUI(AchievementManager achievementManager, Skin skin, float worldWidth, float worldHeight){

        popup = new Stage(new ExtendViewport(worldWidth, worldHeight));
        this.achievementManager = achievementManager;

        // Root overlay layout: fill screen and anchor bottom-right
        root = new Table();
        root.setFillParent(true);
        root.bottom().right();
        root.setTouchable(Touchable.disabled); // never steal input


        // Create 1x1 white pixel texture
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();

        // Toast box
        toastBox = new Table();
        toastBox.setTouchable(Touchable.disabled);
        toastBox.pad(12f);

        //Border
        border = new Table();
        border.setBackground(new TextureRegionDrawable(new TextureRegion(pixel)).tint(ACCENT));

        border.pad(1f); // thin neon line
        border.add(toastBox).grow();
        border.setVisible(false);



        toastBox.setBackground(new TextureRegionDrawable(new TextureRegion(pixel))
                .tint(new Color(0.05f, 0.08f, 0.12f, 0.9f)));

        //Labels inside the toast box
        headerLabel = new Label("Recorded", skin);
        headerLabel.setColor(ACCENT);
        headerLabel.setFontScale(0.4f);

        nameLabel = new Label("", skin);
        nameLabel.setColor(TEXT);
        nameLabel.setWrap(true);
        nameLabel.setFontScale(0.40f);

        descLabel = new Label("", skin);
        descLabel.setColor(MUTED);
        descLabel.setWrap(true);
        descLabel.setFontScale(0.30f);

        float toastWidth = 150f;
        float innerWidth = toastWidth - 24f; // 12 left pad + 12 right pad + 2 for the border to be visible
        toastBox.defaults().left().top().width(innerWidth).fillX();

        toastBox.add(headerLabel).width(innerWidth).row();
        toastBox.add(nameLabel).width(innerWidth).padTop(4f).row();
        toastBox.add(descLabel).width(innerWidth).padTop(2f).row();

        root.add(border).width(toastWidth).minHeight(80f).pad(10f).bottom().right();

        popup.addActor(root);


    }

    /**
     * Finds the achievement by its id, checks if the achievement is not unlocks and calls the method to display it.
     *
     * @param achievementId is a unique identifier of an achievement to be shown.
     */
    public void showAchievement(String achievementId){

        for(Achievement a : achievementManager.getAchievements()){
            if(achievementId.equals(a.id) && !a.isUnlocked){
                slideAchievement(a.name, a.description);
                return;
            }
        }

    }

    /**
     * Sets the achievement text and achievement description to the passed values.
     * Recomputes the layout so the popup size matches the new text.
     * Places the achievement outside the screen.
     * Slides the achievement into the screen and out of the screen through a sequence of actions.
     *
     * @param name is the name of the achievement to be displayed.
     * @param desc is the description of the achievement to be displayed.
     */
    public void slideAchievement(String name, String desc) {
        nameLabel.setText(name);
        descLabel.setText(desc);

        root.pack();
        root.layout();

        float finalX = border.getX();
        float offscreenX = finalX + border.getWidth() + 20f;

        border.clearActions();
        border.setPosition(offscreenX, border.getY());
        border.setVisible(true);

        border.addAction(
                Actions.sequence(
                        Actions.moveTo(finalX, border.getY(), 0.35f, Interpolation.smooth),
                        Actions.delay(2.5f),
                        Actions.moveTo(offscreenX, border.getY(), 0.25f, Interpolation.fade),
                        Actions.visible(false)
                )
        );
    }

    /**
     * Updates and draws the stage.
     *
     * @param delta is the time passed since the last frame.
     */
    public void render(float delta){
        popup.act(delta);
        popup.draw();
    }

}
