package de.tum.cit.fop.maze.map;

import java.util.List;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Properties;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

/**
 * LevelParser
 * Parses a level and allows you to retrieve the level data using getters
 */
public class LevelParser {

    private record ParseEntry(TileType tileType, int x, int y) {
    }

    private String path;

    private List<ParseEntry> parseData;
    private TileType levelData[];
    private int width;
    private int height;
    private boolean parsed;

    /**
     * Creates a parser which will parse the level provided
     * @param path The files internal path
     */
    public LevelParser(String path) {
        this.path = path;
        parsed = false;
    }

    /**
     * Parses the level, after this function is done the level data can be retrieved
     * using getters
     */
    public void parse() {
        // By checking the extension other level formats could be parsed
        if (parsed) {
            return;
        }

        parsePropertiesLevel();

        levelData = new TileType[width * height];
        Arrays.fill(levelData, TileType.Floor);

        for (ParseEntry parseEntry : parseData) {
            levelData[parseEntry.x + parseEntry.y * width] = parseEntry.tileType;
        }
    }

    /**
     * Parses the level data from a standard Java {@code .properties} file.
     * This method iterates through all properties to populate the {@code parseData} list.
     * It simultaneously calculates the level dimensions ({@code width} and {@code height})
     * by finding the maximum x and y coordinates specified in the file.
     */
    private void parsePropertiesLevel() {
        FileHandle fileHandle = Gdx.files.internal(path);
        Properties properties = new Properties();

        try {
            properties.load(fileHandle.read());

        } catch (IOException e) {
            Gdx.app.error("LevelManager", "Error loading map: " + path, e);
        }

        int levelWidth = -1;
        int levelHeight = -1;

        parseData = new ArrayList<>();

        for (String key : properties.stringPropertyNames()) {
            String value = properties.getProperty(key);

            // It decodes that string should splits into 2, where the coma is (without the
            // coma)

            if (key.equals("Width") || key.equals("Height")) {
                continue;
            }

            String[] coords = key.split(",");

            int x = Integer.parseInt(coords[0]);
            levelWidth = Math.max(levelWidth, x);

            int y = Integer.parseInt(coords[1]);
            levelHeight = Math.max(levelHeight, y);

            // Part which is after the = is value in .properties and basically it's our tile
            // type
            int type = Integer.parseInt(value);

            parseData.add(new ParseEntry(TileType.intToTileType(type), x, y));
        }

        width = levelWidth + 1;
        height = levelHeight + 1;

        Gdx.app.log("LevelManager", "Map parsed successfully: " + path);
        parsed = true;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    public TileType[] getLevelData() {
        return this.levelData;
    }
}
