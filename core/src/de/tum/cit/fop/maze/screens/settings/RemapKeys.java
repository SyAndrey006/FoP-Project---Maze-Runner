package de.tum.cit.fop.maze.screens.settings;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.screens.screenbuilder.AbstractScreen;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * A screen to remap key bindings.
 * Allows to remap any key on the keyboard to any available action in the game.
 * Ensures that not duplicates are present.
 * Saves current bindings in a file.
 * Accessible from {@link SettingsScreen}.
 */
public class RemapKeys extends AbstractScreen {
    private Skin skin;

    /**available actions to remap keys to*/
    private enum Action { UP, DOWN, LEFT, RIGHT, SPRINT, CMD, ATTACK, ZOOM }
    private RemapKeys.Action waitingFor = null;

    private TextButton upBtn, downBtn, leftBtn, rightBtn, sprintBtn, cmdBtn, attackBtn, zoomBtn;

    private Screen screen;

    /**
     * A constructor for this screen.
     * Initializes the game, asset manager, old screen, skin.
     * Calls a method to create UI for this screen.
     *
     * @param game is an instance of the game.
     * @param assetManager is an instance of the asset manager.
     * @param screen is an instance of the old screen (either menu or game).
     */
    public RemapKeys(MazeRunnerGame game, AssetManager assetManager, Screen screen) {
        super(game, assetManager);
        skin = assetManager.get(GameConfig.CRAFTACULAR_UI_JSON, Skin.class);
        this.screen = screen;
        createUI();
    }

    /**
     * Called from the constructor.
     * Creates UI for this screen:
     * - creates a table.
     * - initializes buttons and labels.
     * - assigns buttons to their respective actions via {@code hookRemap()}.
     * - creates a button to restore default bindings.
     * - creates a button to return to the settings screen.
     * - fills the table with buttons.
     *
     * Adds a listener to the stage:
     * - listens for an input.
     * - if the action isn't null and the key is not bound, remaps key.
     * - saves new bindings and sets current action to null.
     */
    @Override
    protected void createUI() {
        Table table = new Table();
        table.setFillParent(true);
        table.defaults().pad(5);

        Label title = new Label("Settings", skin);
        title.setFontScale(1.5f);

        // Create buttons
        upBtn = new TextButton(Input.Keys.toString(MazeRunnerGame.controlScheme.Up), skin);
        downBtn = new TextButton(Input.Keys.toString(MazeRunnerGame.controlScheme.Down), skin);
        leftBtn = new TextButton(Input.Keys.toString(MazeRunnerGame.controlScheme.Left), skin);
        rightBtn = new TextButton(Input.Keys.toString(MazeRunnerGame.controlScheme.Right), skin);
        sprintBtn = new TextButton(Input.Keys.toString(MazeRunnerGame.controlScheme.Sprint), skin);
        cmdBtn = new TextButton(Input.Keys.toString(MazeRunnerGame.controlScheme.cmd), skin);
        attackBtn = new TextButton(Input.Keys.toString(MazeRunnerGame.controlScheme.Attack), skin);
        zoomBtn = new TextButton(Input.Keys.toString(MazeRunnerGame.controlScheme.Zoom), skin);

        hookRemap(upBtn, RemapKeys.Action.UP);
        hookRemap(downBtn, RemapKeys.Action.DOWN);
        hookRemap(leftBtn, RemapKeys.Action.LEFT);
        hookRemap(rightBtn, RemapKeys.Action.RIGHT);
        hookRemap(sprintBtn, RemapKeys.Action.SPRINT);
        hookRemap(cmdBtn, RemapKeys.Action.CMD);
        hookRemap(attackBtn, RemapKeys.Action.ATTACK);
        hookRemap(zoomBtn, RemapKeys.Action.ZOOM);

        TextButton retToDefaultBtn = new TextButton("Return to default", skin);
        retToDefaultBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                returnToDefault();
            }
        });

        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new SettingsScreen(game, assetManager, screen));
                dispose();
            }
        });

        // Layout
        table.add(title).colspan(2).padBottom(30).row();

        table.add(new Label("Move Up", skin)).left();
        table.add(upBtn).width(220).row();

        table.add(new Label("Move Down", skin)).left();
        table.add(downBtn).width(220).row();

        table.add(new Label("Move Left", skin)).left();
        table.add(leftBtn).width(220).row();

        table.add(new Label("Move Right", skin)).left();
        table.add(rightBtn).width(220).row();

        table.add(new Label("Sprint", skin)).left();
        table.add(sprintBtn).width(220).row();

        table.add(new Label("Command Line", skin)).left();
        table.add(cmdBtn).width(220).row();

        table.add(new Label("Attack", skin)).left();
        table.add(attackBtn).width(220).row();

        table.add(new Label("Zoom", skin)).left();
        table.add(zoomBtn).width(220).row();


        table.add(retToDefaultBtn).colspan(2).width(400).row();

        table.add(backButton).colspan(2).padTop(30).width(300).height(80);

        // Key capture
        stage.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (waitingFor == null) return false;

                // Block duplicates
                if (isKeyAlreadyBound(keycode, waitingFor)) {return true;}

                switch (waitingFor) {
                    case UP -> MazeRunnerGame.controlScheme.Up = keycode;
                    case DOWN -> MazeRunnerGame.controlScheme.Down = keycode;
                    case LEFT -> MazeRunnerGame.controlScheme.Left = keycode;
                    case RIGHT -> MazeRunnerGame.controlScheme.Right = keycode;
                    case SPRINT -> MazeRunnerGame.controlScheme.Sprint = keycode;
                    case CMD -> MazeRunnerGame.controlScheme.cmd = keycode;
                    case ATTACK -> MazeRunnerGame.controlScheme.Attack = keycode;
                    case ZOOM -> MazeRunnerGame.controlScheme.Zoom = keycode;
                }

                MazeRunnerGame.controlScheme.save();
                refreshButtons();
                waitingFor = null;
                return true;
            }
        });

        stage.addActor(table);
    }

    /**
     * Adds a listener for the given button, assigning the given action to it:
     * 1. The button refreshes all buttons, removing any other instances of "Press key..." UI.
     * 2. Switches remap target to the given action.
     * 3. Sets text to "Press key..." of the given button to show that it's currently waiting for input.
     *
     * @param btn is a button, which represent the current binding of its respective action.
     * @param action is an action, to which the user assigns a new key.
     */
    private void hookRemap(TextButton btn, RemapKeys.Action action) {
        btn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {

                refreshButtons();

                waitingFor = action;

                btn.setText("Press key...");
                stage.setKeyboardFocus(btn);
            }
        });
    }

    /**
     * Updates the text for buttons to display current bindings.
     * Usually called once the bindings change.
     */
    private void refreshButtons() {
        upBtn.setText(Input.Keys.toString(MazeRunnerGame.controlScheme.Up));
        downBtn.setText(Input.Keys.toString(MazeRunnerGame.controlScheme.Down));
        leftBtn.setText(Input.Keys.toString(MazeRunnerGame.controlScheme.Left));
        rightBtn.setText(Input.Keys.toString(MazeRunnerGame.controlScheme.Right));
        sprintBtn.setText(Input.Keys.toString(MazeRunnerGame.controlScheme.Sprint));
        cmdBtn.setText(Input.Keys.toString(MazeRunnerGame.controlScheme.cmd));
        attackBtn.setText(Input.Keys.toString(MazeRunnerGame.controlScheme.Attack));
        zoomBtn.setText(Input.Keys.toString(MazeRunnerGame.controlScheme.Zoom));
    }

    /**
     * Assigns keys to their respective default values (e.g. W/A/S/D for movement, etc.)
     * Saves the new mapping.
     * Updates the text for buttons to display current bindings.
     * Sets waitingFor to null to clear remapping process.
     */
    private void returnToDefault(){
        MazeRunnerGame.controlScheme.Up = Input.Keys.W;
        MazeRunnerGame.controlScheme.Down = Input.Keys.S;
        MazeRunnerGame.controlScheme.Left = Input.Keys.A;
        MazeRunnerGame.controlScheme.Right = Input.Keys.D;
        MazeRunnerGame.controlScheme.Sprint = Input.Keys.SHIFT_LEFT;
        MazeRunnerGame.controlScheme.cmd = Input.Keys.SLASH;
        MazeRunnerGame.controlScheme.Attack = Input.Keys.SPACE;
        MazeRunnerGame.controlScheme.Zoom = Input.Keys.Z;

        MazeRunnerGame.controlScheme.save();
        refreshButtons();
        waitingFor = null;
    }

    /**
     * Checks if the key that the user is currently attempting to assign is not bound to any other action to avoid double binding.
     *
     * @param keycode is a code of the key user is trying to bind.
     * @param target is the action user is trying to bind the key to.
     * @return boolean value representing if the key is bound to any other action. True if bound, false if not bound.
     */
    private boolean isKeyAlreadyBound(int keycode, RemapKeys.Action target) {
        if (target != RemapKeys.Action.UP && MazeRunnerGame.controlScheme.Up == keycode) return true;
        if (target != RemapKeys.Action.DOWN && MazeRunnerGame.controlScheme.Down == keycode) return true;
        if (target != RemapKeys.Action.LEFT && MazeRunnerGame.controlScheme.Left == keycode) return true;
        if (target != RemapKeys.Action.RIGHT && MazeRunnerGame.controlScheme.Right == keycode) return true;
        if (target != RemapKeys.Action.SPRINT && MazeRunnerGame.controlScheme.Sprint == keycode) return true;
        if (target != RemapKeys.Action.CMD && MazeRunnerGame.controlScheme.cmd == keycode) return true;
        if (target != RemapKeys.Action.ATTACK && MazeRunnerGame.controlScheme.Attack == keycode) return true;
        if (target != Action.ZOOM && MazeRunnerGame.controlScheme.Zoom == keycode) return true;
        return false;
    }

}
