package de.tum.cit.fop.maze.ui.console;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.GameScreen;

/**
 * A UI setup for the user to be able to send commands.
 */
public class CommandLineUI {
    private final Stage stage;
    private final Table root;
    private final TextField input;
    private final GameCommandHandler handler;

    private boolean open = false;

    /**
     * Command Line UI Constructor.
     * Initializes a handler.
     * Creates a text field which submits the command when "Enter" input is received.
     *
     * @param skin is a skin for UI.
     * @param handler is an instance of a handler class.
     * @param worldWidth is the width of the screen.
     * @param worldHeight is the height of the screen.
     */
    public CommandLineUI(Skin skin, GameCommandHandler handler, float worldWidth, float worldHeight) {
        this.handler = handler;

        stage = new Stage(new ExtendViewport(worldWidth*2, worldHeight*2));

        root = new Table(skin);
        root.setFillParent(true);

        input = new TextField("", skin);


        // Enter = submit
        input.addListener(new InputListener() {
            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == Input.Keys.ENTER) {
                    submit();
                    return true;
                }
                return false;
            }
        });

        root.bottom().left().pad(10);
        root.add(input).width(400).height(50);
        root.setVisible(false);
        stage.addActor(root);
    }

    /**
     * Get the command, reset the text field and send the command to the handler.
     */
    private void submit() {
        String cmd = input.getText().trim().toLowerCase();
        input.setText("");
        if (!cmd.isEmpty()) handler.handle(cmd);
    }

    /**
     * Opens the console:
     * - makes it visible,
     * - gets control.
     */
    public void open() {
        open = true;
        input.setText("");
        root.setVisible(true);
        stage.setKeyboardFocus(input);
    }

    /**
     * Closes the console:
     * - makes it invisible,
     * - gives up control.
     */
    public void close() {
        open = false;
        root.setVisible(false);
        stage.unfocusAll();
    }

    public void render(float delta) {
        if (!open) return;
        stage.act(delta);
        stage.draw();
    }

    /**
     * Resizes the stage to match the current window size.
     *
     * @param width is the current window width.
     * @param height is the current window height.
     */
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Frees up resources by disposing of the stage.
     */
    public void dispose() {
        stage.dispose();
    }

    /**
     * @return a toggle if the console is open.
     */
    public boolean isOpen() {
        return open;
    }

    /**
     * @return the stage.
     */
    public Stage getStage() {
        return stage;
    }
}
