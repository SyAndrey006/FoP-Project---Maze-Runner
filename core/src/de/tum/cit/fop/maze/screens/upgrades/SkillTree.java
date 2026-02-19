package de.tum.cit.fop.maze.screens.upgrades;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.MenuScreen;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.PlayerStats;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.utils.GameConfig;
/**
 * A screen that allows the player to upgrade stats and abilities using level points you get from leveling up.
 * Displays current stats and a list of available upgrades.
 */
public class SkillTree extends AbstractScreen {
    private Skin skin;
    private PlayerStats stats;
    private Label xpLabel;
    private Screen previousScreen;
    private MazeRunnerGame game;

    /**
     * Constructs a new SkillTree screen.
     *
     * @param game           The main game instance.
     * @param assetManager   The asset manager for loading resources.
     * @param previousScreen The screen to return to when the back button is pressed.
     * @param player         The player instance whose stats are being upgraded.
     */
    public SkillTree(MazeRunnerGame game, AssetManager assetManager, Screen previousScreen, Player player) {
        super(game, assetManager);
        this.previousScreen = previousScreen;
        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        this.game=game;

        this.stats = player.getPlayerStats();

        if (this.stats == null) {
            this.stats = new PlayerStats();
        }

        createUI();
    }

    /**
     * Creates the UI elements for the skill tree screen.
     * That includes the upgrades on the right and the current stats on the left.
     */
    @Override
    protected void createUI() {
        Table rootTable = new Table();
        rootTable.setFillParent(true);
        stage.addActor(rootTable);

        Table table = new Table();
        table.defaults().pad(5);

        Label title = new Label("Adaptation", skin);
        title.setFontScale(1.2f);
        xpLabel = new Label("Available Parameter Points: " + stats.levelPoints + " (Level " + stats.currentLevel + ")", skin);
        xpLabel.setFontScale(0.9f);

        table.add(title).padBottom(10).colspan(2).row();
        table.add(xpLabel).padBottom(20).colspan(2).row();

        Table contentTable = new Table();
        Table statsTable = new Table();
        statsTable.top().left();

        addStatLabel(statsTable, "Max Health: "+stats.maxHealth);
        addStatLabel(statsTable, "Damage: " + stats.damage);
        addStatLabel(statsTable, "Attack Cooldown: "+ stats.attackCooldown);
        addStatLabel(statsTable, "Attack Hitbox: " +stats.attackHitboxWidth/GameConfig.SCALE+"*"+stats.attackHitboxHight/GameConfig.SCALE);
        addStatLabel(statsTable, "Move Speed: "+stats.PlayerAcc);
        addStatLabel(statsTable, "Max Stamina: "+stats.maxStamina);
        addStatLabel(statsTable, "Stamina Regen: "+ stats.staminaRegenRate);
        addStatLabel(statsTable, "Drain Rate: "+stats.staminaDrainRate);

        contentTable.add(statsTable).top().left().padRight(60);

        Table upgradesTable = new Table();
        upgradesTable.top().left();

        addUpgradeRow(upgradesTable, "Iron Skin", "+2 Max Health.", 1, false, false, () -> {
            stats.maxHealth += 2;
            stats.currentHealth += 2;
        });
        addUpgradeRow(upgradesTable, "Sharpened Sword", "+1 Damage.", 1, false, false, () -> {
            stats.damage += 1;
        });

        addUpgradeRow(upgradesTable, "Lighter Sword", "-0.15 Attack Cooldown.", 2, stats.hasLighterSword, false, () -> {
            stats.hasLighterSword = true;
            stats.attackCooldown -= 0.15f;
        });
        boolean isLighterSwordLocked = !stats.hasLighterSword;
        addUpgradeRow(upgradesTable, "Longer Blade", "Increase Attack Radius.", 2, stats.hasBiggerSword, isLighterSwordLocked, () -> {
            stats.hasBiggerSword = true;
            stats.attackHitboxWidth += 3 * GameConfig.SCALE;
            stats.attackHitboxHight += 3 * GameConfig.SCALE;
        });
        addUpgradeRow(upgradesTable, "Increased Pace", "+5 Speed.", 1, stats.hasSpeedBoost, false, () -> {
            stats.hasSpeedBoost = true;
            stats.PlayerAcc += 5f;
            stats.PlayerSprintAcc = stats.PlayerAcc * 2;
        });
        addUpgradeRow(upgradesTable, "Lung Capacity", "+1.0 Max Stamina.", 1, stats.hasStaminaMaxUpgrade, false, () -> {
            stats.hasStaminaMaxUpgrade = true;
            stats.maxStamina += 1.0f;
            stats.currentStamina = stats.maxStamina;
        });
        boolean isRegenLocked = !stats.hasStaminaMaxUpgrade;
        addUpgradeRow(upgradesTable, "Second Wind", "+0.25 Stamina Regen. (Requires 'Lung Capacity' To Be Unlocked)", 1, stats.hasStaminaRegenUpgrade, isRegenLocked, () -> {
            stats.hasStaminaRegenUpgrade = true;
            stats.staminaRegenRate += 0.25f;
        });
        boolean isDrainLocked = !stats.hasStaminaMaxUpgrade;
        addUpgradeRow(upgradesTable, "Marathon Runner", "-0.2 Stamina Drain. (Requires 'Lung Capacity' To Be Unlocked)", 1, stats.hasStaminaDrainUpgrade, isDrainLocked, () -> {
            stats.hasStaminaDrainUpgrade = true;
            stats.staminaDrainRate -= 0.2f;
            if (stats.staminaDrainRate < 0.1f) stats.staminaDrainRate = 0.1f;
        });

        contentTable.add(upgradesTable).top().left();
        table.add(contentTable).colspan(2).row();

        TextButton backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (previousScreen != null && previousScreen instanceof GameScreen) {
                    game.setScreen(previousScreen);
                    ((GameScreen) previousScreen).setPaused(true);
                } else {
                    game.setScreen(new MenuScreen(game, assetManager));
                }
            }
        });

        table.add(backBtn).padTop(20).colspan(2).width(140).height(50);

        rootTable.center();
        rootTable.add(table);
    }

    /**
     * Adds a label displaying a player stat to the stats table.
     *
     * @param table The table to add the label to.
     * @param name  The name of the stat.
     */
    private void addStatLabel(Table table, String name) {
        table.add(new Label(name, skin)).left().padRight(10).padBottom(42).padTop(12).row();
    }

    /**
     * Adds a row for a skill upgrade to the main table.
     *
     * @param table        The table to add the row to.
     * @param name         The name of the upgrade.
     * @param desc         The description of the upgrade.
     * @param cost         The cost of the upgrade in level points.
     * @param isUnlocked   Whether the upgrade is already unlocked (purchased).
     * @param noRootSkill  Whether the prerequisite skill is missing (locked).
     * @param onUnlock     The action to execute when the upgrade is purchased.
     */
    private void addUpgradeRow(Table table, String name, String desc, int cost, boolean isUnlocked, boolean noRootSkill, Runnable onUnlock) {
        table.add(new Label(name + " (" + cost + " Point)", skin)).left().padRight(10);
        String btnText = "Apply";
        if (isUnlocked) btnText = "Integrated";
        else if (noRootSkill) btnText = "Restricted";

        TextButton buyBtn = new TextButton(btnText, skin);

        if (isUnlocked || noRootSkill) {
            buyBtn.setDisabled(true);
        }

        buyBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!isUnlocked && !noRootSkill && stats.levelPoints >= cost) {
                    stats.levelPoints -= cost;
                    onUnlock.run();
                    game.setScreen(new SkillTree(game, assetManager, previousScreen, ((GameScreen) previousScreen).getPlayer()));
                }
            }
        });

        table.add(buyBtn).width(200).height(50).padBottom(5).row();
        Label descLabel = new Label(desc, skin);
        descLabel.setFontScale(0.7f);
        table.add(descLabel).colspan(2).left().padBottom(10).row();
    }
}