package de.tum.cit.fop.maze.ui.hud;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScalingViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.GameState;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.utils.GameConfig;
import com.badlogic.gdx.files.FileHandle;
import org.w3c.dom.Text;


/**
 * Heads-Up Display
 * Responsible for visuals on top of the gameplay:
 * - Tracks hp,
 * - Tracks stamina,
 * - Tracks level and xp,
 * - Tracks the amount of coins.
 * Displays an arrow pointing to the nearest exit.
 * Displays visual effects:
 * - vignette,
 * - red vignette for low hp mode.
 * Informs the player of the current level (stage) when loading the progress.
 */

public class Hud {

    private final Stage stage;
    private final Skin skin;
    private final AssetManager assetManager;
    private final Label centerMessageLabel;

    //HP
    private int maxHP;

    //HP bar
    private Stack hpStack;
    private Table hpTrack;
    private Image hpFill;
    private Label hpLabel;

    private static final float HP_W = 90f;
    private static final float HP_H = 12f;
    private static final Color HP_RED = new Color(0.85f, 0.18f, 0.18f, 1f);

    //Key
    private TextureRegion keyTexture;
    private final Image key;

    //Exit Arrow
    private Texture exitArrowTexture;
    private Image exitArrow;
    private static final float EXIT_ARROW_ROTATION_OFFSET_DEG = 0f;

    //Bars
    private Texture pixelTexture;
    private Table staminaTrack;
    private Image staminaFill;
    private float staminaFullWidth;

    private Table xpTrack;
    private Image xpFill;
    private float xpFullWidth = 100f;

    //Coins/Level
    private TextureRegion coinTexture;
    private Image coinIcon;
    private final Label coinsLabel;
    private final Label levelLabel;

    private Texture vignetteTexture;
    private Image vignette;

    private Texture bloodTexture;
    private Image blood;

    private static final float BAR_H = 3f;

    private static final Color PANEL_DARK = new Color(0.05f, 0.08f, 0.12f, 0.9f);
    private static final Color STAMINA_YELLOW = new Color(1f, 0.85f, 0.2f, 1f);
    private static final Color XP_ACCENT = new Color(0.75f, 0.20f, 1.00f, 1f);

    /**
     * HUD Constructor.
     * Creates the HUD and loads UI assets required for rendering.
     * Creates a table: builds hp bar, stamina bar, xp bar.
     * Displays the amount of coins, the current level of the player, current hp of the player via text form (labels).
     * Displays an arrow pointing to the nearest exit above screen's center.
     * Creates a regular vignette and a vignette for blood. The latter one is set to invisible, until the player has low hp.
     *
     * @param skin UI skin used for widgets
     * @param assetManager asset manager used to load HUD sounds/textures
     * @param maxHP maximum player HP used to scale the health bar
     */
    public Hud(Skin skin, int maxHP, AssetManager assetManager){
        this.assetManager = assetManager;

        centerMessageLabel = new Label("", skin);
        centerMessageLabel.setFontScale(1.5f);
        centerMessageLabel.setAlignment(Align.center);
        centerMessageLabel.setColor(1f, 1f, 1f, 0f);

        Table centerTable = new Table();
        centerTable.setFillParent(true);
        centerTable.add(centerMessageLabel).center();
        centerTable.setTouchable(Touchable.disabled);

        assetManager.load(GameConfig.FILE_LOOT, Texture.class);
        assetManager.finishLoadingAsset(GameConfig.FILE_LOOT);
        Texture loot = assetManager.get(GameConfig.FILE_LOOT, Texture.class);

        this.skin = skin;
        this.stage = new Stage(new ExtendViewport(480, 480));

        this.maxHP = maxHP;

        if(loot!=null){
            keyTexture = TextureRegion.split(loot, 16, 16)[1][0];
        }


        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixelTexture = new Texture(pm);
        pm.dispose();

        //Root layout
        Table root = new Table();
        root.setFillParent(true);
        root.top().left();
        root.pad(10);

        //Left cluster:
        Table left = new Table();

        Table hpWrapper = buildHpWrapper();
        left.add(hpWrapper).left().top();

        key = new Image(keyTexture);
        key.getColor().a = 0.35f;
        left.add(key).padLeft(10).size(24, 24).padTop(-6f);

        FileHandle arrowFile = Gdx.files.internal("ui/hud/exit_arrow.png");
        if (arrowFile.exists()) {
            exitArrowTexture = new Texture(arrowFile);
            exitArrow = new Image(exitArrowTexture);

            // Make rotation happen around center
            exitArrow.setOrigin(Align.center);

            // Hide until GameScreen has a valid target
            exitArrow.setVisible(false);

            exitArrow.setPosition(this.stage.getWidth()/2, this.stage.getHeight()/2 + 80);
            exitArrow.setSize(18, 11);

            stage.addActor(exitArrow);
        }

        //Right Cluster
        Table right = new Table();
        right.top().right();
        right.defaults().right().top();

        if(loot != null){
            coinTexture = TextureRegion.split(loot, 16, 16)[0][1];
            coinIcon = new Image(coinTexture);
        }


        coinsLabel = new Label("0", skin);
        coinsLabel.setFontScale(0.5f);
        coinsLabel.setAlignment(Align.right);

        levelLabel = new Label("1", skin);
        levelLabel.setFontScale(0.4f);
        levelLabel.setAlignment(Align.right);

        buildXpBar();

        Table coinsRow = new Table();
        coinsRow.top().right();
        coinsRow.defaults().top().right();

        coinsRow.add(coinsLabel).right().padRight(3);
        coinsRow.add(coinIcon).size(30f).padTop(-6f).right();

        Table xpRow = new Table();
        xpRow.top().right();
        xpRow.defaults().top().right();

        xpRow.add(levelLabel).right().padRight(6).top();
        xpRow.add(xpTrack).width(xpFullWidth).height(BAR_H).right().top().padTop(5f);

        Table rightToast = new Table();
        rightToast.top().right();
        rightToast.defaults().top().right();

        rightToast.add(xpRow).right().row();
        rightToast.add(coinsRow).right().padTop(1);

        right.add(rightToast);

        //Compose root
        root.add(left).left().top();
        root.add().expandX();
        root.add(right).right().top().padRight(4);
        root.row();

        levelLabel.setFontScale(0.4f);
        coinsLabel.setFontScale(0.5f);

        vignetteTexture = makeVignette(512, 0.45f, 1.0f, 0.65f);
        bloodTexture = makeBloodVignette(512, 0.65f, 1f, 0.45f);
        vignette = new Image(vignetteTexture);
        blood = new Image(bloodTexture);

        vignette.setFillParent(true);
        vignette.setTouchable(Touchable.disabled);
        vignette.setColor(Color.BLACK);

        blood.setFillParent(true);
        blood.setTouchable(Touchable.disabled);
        blood.setColor(0.65f, 0.12f, 0.12f, 1f);
        blood.setVisible(false);

        stage.addActor(vignette);
        stage.addActor(blood); // behind UI
        stage.addActor(root); // UI on top
        stage.addActor(centerTable);

        setStamina(1f, 1f); //full
        setXp(0f, 1f);
    }

    /**
     * Displays a text in the center of the screen.
     * Usually is called when loading a level to inform the palyer of the current level (stage).
     *
     * @param text text to be displayed in the center of the screen.
     */
    public void showFadeText(String text) {
        centerMessageLabel.setText(text);

        centerMessageLabel.clearActions();

        Color c = centerMessageLabel.getColor();
        centerMessageLabel.setColor(c.r, c.g, c.b, 0f);

        centerMessageLabel.addAction(Actions.sequence(
                Actions.fadeIn(0.3f),
                Actions.delay(1f),
                Actions.fadeOut(0.3f)
        ));
    }


    /**
     * Builds the HP bar: dark track as table background, red fill as an image on top.
     * Places a label on top to display the hp in text form.
     * Builds a stamina bar with the same width as the hp bar and places it in the same table under the hp bar.
     */
    public Table buildHpWrapper(){
        Table hpWrapper = new Table();

        // Track + fill
        TextureRegionDrawable baseTrack = new TextureRegionDrawable(new TextureRegion(pixelTexture));
        Drawable track = baseTrack.tint(PANEL_DARK);

        TextureRegionDrawable baseFill = new TextureRegionDrawable(new TextureRegion(pixelTexture));
        Drawable fill = baseFill.tint(HP_RED);

        hpTrack = new Table();
        hpTrack.setBackground(track);

        hpFill = new Image(fill);
        hpFill.setOrigin(0f, 0f);
        hpTrack.add(hpFill).left().width(HP_W).height(HP_H);

        // Label on top (centered)
        hpLabel = new Label("0/0", skin);
        hpLabel.setFontScale(0.4f);
        hpLabel.setAlignment(Align.center);

        Table labelWrap = new Table();
        labelWrap.setFillParent(true);
        labelWrap.add(hpLabel).center();

        hpStack = new Stack();
        hpStack.add(hpTrack);
        hpStack.add(labelWrap);

        hpWrapper.add(hpStack).width(HP_W).height(HP_H).left().top().row();

        // stamina bar under HP bar
        staminaFullWidth = HP_W;
        buildStaminaBar();
        hpWrapper.add(staminaTrack).width(staminaFullWidth).height(BAR_H).padTop(3).left();

        return hpWrapper;
    }

    /**
     * Builds the Stamina bar: dark track as table background, yellow fill as an image on top.
     */
    public void buildStaminaBar(){
        TextureRegionDrawable baseTrack = new TextureRegionDrawable(new TextureRegion(pixelTexture));
        Drawable track = baseTrack.tint(PANEL_DARK);
        TextureRegionDrawable baseFill = new TextureRegionDrawable(new TextureRegion(pixelTexture));
        Drawable fill = baseFill.tint(STAMINA_YELLOW);

        staminaTrack = new Table();
        staminaTrack.setBackground(track);

        staminaFill = new Image(fill);
        staminaFill.setOrigin(0f, 0f);
        staminaTrack.add(staminaFill).left().width(staminaFullWidth).height(BAR_H);

    }

    /**
     * Builds the XP bar: dark track as table background, purple fill as an image on top.
     */
    private void buildXpBar(){
        TextureRegionDrawable baseTrack = new TextureRegionDrawable(new TextureRegion(pixelTexture));
        Drawable track = baseTrack.tint(PANEL_DARK);
        TextureRegionDrawable baseFill = new TextureRegionDrawable(new TextureRegion(pixelTexture));
        Drawable fill = baseFill.tint(XP_ACCENT);

        xpTrack = new Table();
        xpTrack.setBackground(track);

        xpFill = new Image(fill);
        xpFill.setOrigin(0f, 0f);
        xpTrack.add(xpFill).left().width(xpFullWidth).height(BAR_H);
    }

    /**
     * Calculates hp ratio, sets hp as a scale and a text.
     * If hp gets low, shows blood vignette.
     *
     * @param hp current number of hit points of the player.
     */
    public void setLives(int hp){
        // update bar + text
        float ratio = (maxHP <= 0) ? 0f : (hp / (float) maxHP);
        ratio = MathUtils.clamp(ratio, 0f, 1f);

        if (hpFill != null) hpFill.setScaleX(ratio);
        if (hpLabel != null) hpLabel.setText(hp + "/" + maxHP);

        // low HP blood overlay
        blood.setVisible(ratio <= 0.25f);
    }

    /**
     * sets maximum hp.
     *
     * @param maxHP maximum hp to be set.
     */
    public void setMaxHP(int maxHP){
        this.maxHP = Math.max(1, maxHP);
    }

    /**
     * Calculates the ratio and sets stamina.
     *
     * @param current current stamina value.
     * @param max maximum stamina value.
     * @param max maximum stamina value.
     */
    public void setStamina(float current, float max){
        float ratio = current/max;
        ratio = MathUtils.clamp(ratio, 0f, 1f);
        staminaFill.setScaleX(ratio);
    }

    /**
     * sets label's text to the passed level.
     *
     * @param level a value that represents current level of the character.
     */
    public void setLevel(int level){
        levelLabel.setText(level);
    }

    /**
     * Calculates ratios of the current xp to the xp needed to the next level and sets the scale accordingly.
     *
     * @param current current amount of xp.
     * @param toNextLevel the amount of xp needed to reach the next level.
     */
    public void setXp(float current, float toNextLevel){
        float ratio = current/toNextLevel;
        ratio = MathUtils.clamp(ratio, 0f, 1f);
        xpFill.setScaleX(ratio);
    }

    /**
     * Displays the number of coins based on the passed parameter.
     *
     * @param coins number of coins to display in the label.
     */
    public void setCoins(int coins){
        coinsLabel.setText(Math.max(0, coins));
    }

    /**sets alpha for the key depending on its found status
     *
     * @param found flag that represents if the key has been found.
    */
    public void setKeyFound(boolean found) {
        key.getColor().a = found ? 1f : 0.35f;
    }

    /**sets visibility for the arrow*/
    public void setExitArrowVisible(boolean visible) {
        if (exitArrow != null) exitArrow.setVisible(visible);
    }

    /**
     * Makes the arrow face the nearest exit.
     *
     * @param angleDeg angle in degrees from the player to the nearest exit.
     */
    public void setExitArrowAngle(float angleDeg) {
        if (exitArrow == null) return;
        exitArrow.setOrigin(exitArrow.getWidth() / 2f, exitArrow.getHeight() / 2f);
        exitArrow.setRotation(angleDeg + EXIT_ARROW_ROTATION_OFFSET_DEG);
    }

    /**
     * updates the stage and draws it.
     *
     * @param delta is the amount of time passed since the last frame.
     */
    public void render(float delta){
        stage.act(delta);
        stage.draw();
    }

    /**
     * Updates the stage viewport after the window size changes.
     *
     * @param width  new window width in pixels
     * @param height new window height in pixels
     */
    public void resize(int width, int height){
        stage.getViewport().update(width, height, true);
    }

    /**
     * free up resources when Hud is not needed anymore.
     */
    public void dispose(){
        stage.dispose();
        if (exitArrowTexture != null) exitArrowTexture.dispose();
        //if (coinTexture != null) coinTexture.dispose();
        if (pixelTexture != null) pixelTexture.dispose();
        assetManager.unload(GameConfig.FILE_LOOT);
        if(vignetteTexture != null) vignetteTexture.dispose();
    }


    /**
     * Creates a vignette based on the given parameters:
     * 1. Creates a pixmap with the given size.
     * 2. Calculates the coordinates of the center of the pixmap and computes the maximum possible radius.
     * 3. Iterates over every pixel of the pixmap.
     * 4. Measures how far each pixel from the center and converts into percentage [0-1].
     * 5. Clamps the percentage into inner-outer zone.
     * 6. Calculates pixel's alpha and draws it.
     *
     * @param size for a pixmap
     * @param inner - responsible for the place the vignette starts to appear. float value from 0 (center of the screen) to 1 (edges).
     * @param outer - responsible for the place the vignette reaches its maximum alpha. float value from 0 (center of the screen) to 1 (edges).
     * @param maxAlpha - maximum alpha reachable by vignette.
     * @return texture of a vignette.
     */
    public static Texture makeVignette(int size, float inner, float outer, float maxAlpha) {
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);

        float cy = (size-1)/2f, cx = (size - 1)/2f;
        float maxR = (float) Math.sqrt(cx*cx+cy*cy);

        for(int y = 0; y < size; y++){
            for(int x = 0; x < size; x++){

                float dy = y-cy, dx = x - cx;
                float r = (float) Math.sqrt(dy*dy+dx*dx) / maxR;

                float t = (r-inner)/(outer-inner);
                t = Math.max(0f, Math.min(1f, t));
                float a = t * maxAlpha;

                pm.setColor(1f, 1f, 1f, a);
                pm.drawPixel(x, y);
            }
        }

        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    public Stage getStage(){
        return stage;
    }

    /**
     * Creates a vignette based on the given parameters:
     * 1. Creates a pixmap with the given size.
     * 2. Calculates the coordinates of the center of the pixmap.
     * 3. Iterates over every pixel of the pixmap.
     * 4. Computes a normalized value r describing how far each pixel is from the center.
     * 5. Converts r into a fade amount between inner and outer and clamps it to [0, 1].
     * 6. Calculates pixel's alpha and draws it.
     *
     * @param size for a pixmap
     * @param inner - responsible for the place the vignette starts to appear. float value from 0 (center of the screen) to 1 (edges).
     * @param outer - responsible for the place the vignette reaches its maximum alpha. float value from 0 (center of the screen) to 1 (edges).
     * @param maxAlpha - maximum alpha reachable by vignette.
     * @return texture of a vignette.
     */
    private Texture makeBloodVignette(int size, float inner, float outer, float maxAlpha) {
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);

        float cy = (size-1)/2f, cx = (size - 1)/2f;
        for(int y = 0; y < size; y++){
            for(int x = 0; x < size; x++){
                float dy = y-cy, dx = x - cx;
                float nx = Math.abs(dx) / cx;
                float ny = Math.abs(dy) / cy;
                float p = 3f;
                float r = (float)Math.pow(Math.pow(nx, p) + Math.pow(ny, p), 1f/p);

                float t = (r-inner)/(outer-inner);
                t = Math.max(0f, Math.min(1f, t));
                float a = t * maxAlpha;

                pm.setColor(1f, 1f, 1f, a);
                pm.drawPixel(x, y);
            }
        }

        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    /**
     * Sets the position of the arrow depending on the application of zoom.
     * Called whenever camera changes its zoom.
     *
     * @param zoom is a zoom flag.
     */
    public void zoomArrow(boolean zoom){
        exitArrow.setSize(18, 11);
        if(zoom){
            exitArrow.setPosition(this.stage.getWidth()/2 + exitArrow.getWidth()/2 + 5, this.stage.getHeight()/2 + 85);

        }else{
            exitArrow.setPosition(this.stage.getWidth()/2 + exitArrow.getWidth()/2 - 3, this.stage.getHeight()/2 + 60);
        }

    }

    /**@return vignette image*/
    public Image getVignette() {
        return vignette;
    }

    /**
     * @return blood Image.
     */
    public Image getBlood() {
        return blood;
    }
}
