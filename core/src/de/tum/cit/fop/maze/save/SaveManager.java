package de.tum.cit.fop.maze.save;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
/**
 * Manages saving and loading of game data using JSON.
 */
public class SaveManager {
    private final Json json;

    /**
     * Constructs a new SaveManager.
     * @param json The Json instance to use for serialization.
     */
    public SaveManager(Json json) {
        this.json = new Json();
        this.json.setUsePrototypes(false);
    }

    /**
     * Saves an object to a file in JSON format.
     *
     * @param data     The object to save.
     * @param fileName The name of the file to save to.
     */
    public void saveGame(Object data, String fileName){
        String text=json.toJson(data);
        FileHandle file= Gdx.files.local(fileName);
        file.writeString(text, false);
        System.out.println("Saved " + data.getClass().getSimpleName() + " to " + fileName);
    }

    /**
     * Loads an object from a JSON file.
     *
     * @param <T>      The type of the object to load.
     * @param type     The class of the object.
     * @param fileName The name of the file to load from.
     * @return The loaded object, or null if the file does not exist.
     */
    public <T> T loadState(Class<T> type, String fileName){
        FileHandle file=Gdx.files.local(fileName);

        if (!file.exists()){
            return null;
        }

        String text=file.readString();
        return json.fromJson(type, text);
    }

}
