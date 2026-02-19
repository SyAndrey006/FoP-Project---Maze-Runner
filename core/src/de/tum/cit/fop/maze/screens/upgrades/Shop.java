package de.tum.cit.fop.maze.screens.upgrades;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.MenuScreen;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.PlayerStats;
import de.tum.cit.fop.maze.save.SaveManager;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * A screen that allows the player to purchase consumable items using coins.
 * Things like medkits, energy drinks, and shield gens can be bought here.
 */
public class Shop extends AbstractScreen {
    private Skin skin;
    private PlayerStats stats;
    private Label coinsLabel;
    private Screen previousScreen;
    private MazeRunnerGame game;
    private Player player;

    /**
     * Constructs a new Shop screen.
     *
     * @param game           The main game instance.
     * @param assetManager   The asset manager for loading resources.
     * @param previousScreen The screen to return to when the back button is pressed.
     * @param player         The player instance to apply immediate effects to.
     */
    public Shop(MazeRunnerGame game, AssetManager assetManager, Screen previousScreen, Player player) {
        super(game, assetManager);
        this.previousScreen = previousScreen;
        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        this.game=game;
        this.player=player;
        this.stats = player.getPlayerStats();

        if (this.stats == null) {
            this.stats = new PlayerStats();
        }

        createUI();
    }

    /**
     * Creates the UI elements for the shop screen.
     */
    @Override
    protected void createUI() {
        Table table = new Table();
        table.setFillParent(true);

        Label title = new Label("Supplies", skin);
        title.setFontScale(1.5f);
        coinsLabel = new Label("Coins Available: " + stats.coins, skin);

        table.add(title).padBottom(20).row();
        table.add(coinsLabel).padBottom(20).row();

        addUpgradeRow(table, "Energy Drink", "Refreshes Stamina.", 150, false,  () -> {
            player.regainStamina();
        });
        addUpgradeRow(table, "Bondage", "Restores 1 HP.", 250, !(stats.currentHealth<stats.maxHealth),  () -> {
            player.heal(1);
        });
        addUpgradeRow(table, "Med Spray", "Restores 3 HP.", 500, !(stats.currentHealth<stats.maxHealth),  () -> {
            player.heal(3);
        });
        addUpgradeRow(table, "Medkit", "Restores All HP.", 1500, !(stats.currentHealth<stats.maxHealth),  () -> {
            stats.currentHealth=stats.maxHealth;
        });
        addUpgradeRow(table, "Shield Generator", "Provides A Temporary Shield.", 1000, false,  () -> {
            player.shield(10.0f);
        });

        TextButton backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (previousScreen != null  && previousScreen instanceof GameScreen) {
                    game.setScreen(previousScreen);
                    ((GameScreen) previousScreen).setPaused(true);
                } else {
                    game.setScreen(new MenuScreen(game, assetManager));
                }
            }
        });

        table.add(backBtn).padTop(30).width(200);
        stage.addActor(table);
    }

    /**
     * Adds a row for a purchasable item to the shop table.
     * Press buyBtn to purchase and apply the effect to the player.
     *
     * @param table        The table to add the row to.
     * @param name         The name of the item.
     * @param desc         The description of the item.
     * @param cost         The cost of the item in coins.
     * @param cantBeBought If true, the buy button will be disabled.
     * @param onUnlock     The action to execute when the item is purchased.
     */
    private void addUpgradeRow(Table table, String name, String desc, int cost, boolean cantBeBought, Runnable onUnlock) {
        table.add(new Label(name + " (" + cost + " Coins)", skin)).left().padRight(10);
        String btnText = "Acquire";
        if (cantBeBought||stats.coins<cost) btnText = "Unavailable";

        TextButton buyBtn = new TextButton(btnText, skin);

        if (cantBeBought||stats.coins<cost) {
            buyBtn.setDisabled(true);
        }

        buyBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!cantBeBought  && stats.coins >= cost) {
                    stats.coins -= cost;
                    onUnlock.run();
                    game.setScreen(new Shop(game, assetManager, previousScreen, ((GameScreen) previousScreen).getPlayer()));
                }
            }
        });

        table.add(buyBtn).width(250).padBottom(5).padLeft(20).row();
        table.add(new Label(desc, skin)).colspan(2).left().padBottom(15).row();
    }

}