package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

/**
 * Stores key bindings for in-game actions
 */
public class ControlScheme {
    public int Up = Keys.W;
    public int Down = Keys.S;
    public int Left = Keys.A;
    public int Right = Keys.D;
    public int Sprint = Keys.SHIFT_LEFT;
    public int Attack = Keys.SPACE;
    public int cmd = Keys.SLASH;
    public int Zoom = Keys.Z;

    private static final String FILE = GameConfig.CONTROLS_FILE;

    /**
     * Loads control scheme from the file; In case the file doesn't exist, creates a default control scheme.
     * @return the control scheme
     */
    public static ControlScheme load() {
        Json json = new Json();
        FileHandle file = Gdx.files.local(FILE);

        if (file.exists()) {
            return json.fromJson(ControlScheme.class, file);
        }

        ControlScheme scheme = new ControlScheme();
        scheme.save();
        return scheme;
    }

    /**
     * Saves current control scheme in the file
     */
    public void save() {
        Json json = new Json();
        Gdx.files.local(FILE).writeString(json.prettyPrint(this), false);
    }
}
