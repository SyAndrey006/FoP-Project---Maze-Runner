package de.tum.cit.fop.maze.map;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import de.tum.cit.fop.maze.map.tiles.*;
import de.tum.cit.fop.maze.objects.dynamicObjects.GameEntity;
import de.tum.cit.fop.maze.objects.dynamicObjects.player.Player;
import de.tum.cit.fop.maze.objects.loot.LootManager;
import de.tum.cit.fop.maze.utils.GameConfig;

/**
 * Level
 *
 * This is the level class, it controls all rendering and updating of the map.
 * It stores the level as an array of TileTypes, this allows for efficient
 * storage and retreival of data related to the level
 * different level types use managers which need to be registered manually, each
 * manager fulfills the TileManager interface.
 */
public class Level {
    final static int NUM_TILE_TYPES = 8;

    private int width;
    private int height;

    private TileType tiles[];
    private TileManager tileManagers[];

    private TileMap tileMap;

    private Vector2 worldPos;

    private LootManager lootManager;
    private Player currentPlayer; // Save link to the player

    // Loads a level using the provided texture

    /**
     * This constructs the level using a tile texture, the tiletype array and the
     * width and height of the level
     */
    public Level(Texture tileMapTexture, TileType tiles[], int width, int height) {
        this.tiles = tiles;
        this.width = width;
        this.height = height;
        this.worldPos = new Vector2();

        this.lootManager = new LootManager();

        try {
            this.tileMap = new TileMap(tileMapTexture, 32);
        } catch (Exception ignore) {
        }

        this.tileManagers = new TileManager[NUM_TILE_TYPES];
        initTileManagers();
    }

    
    /**
     * This function initializes the tile managers;
     */
    private void initTileManagers() {
        // This should always be true unless something cursed is going on
        assert (tileManagers.length == NUM_TILE_TYPES);
        tileManagers[TileType.Wall.toInt()] = new WallManager(new TextureRegion[] { tileMap.getTile(0),
        tileMap.getTile(1), tileMap.getTile(2), tileMap.getTile(3), tileMap.getTile(4) }, this);
        tileManagers[TileType.Entry.toInt()] = new EntryPointManager(tileMap.getTile(9));
        tileManagers[TileType.Exit.toInt()] = new ExitManager(tileMap.getTile(10), tileMap.getTile(11));
        tileManagers[TileType.Trap.toInt()] = new TrapManager(tileMap.getTile(6), this);
        tileManagers[TileType.Enemy.toInt()] = new EnemyManager(tileMap.getTile(6), tileMap.getTile(8), this);
        tileManagers[TileType.Key.toInt()] = new KeyTileManager(tileMap.getTile(6), tileMap.getTile(7), lootManager);
        tileManagers[TileType.Floor.toInt()] = new WallManager(new TextureRegion[] { tileMap.getTile(6) }, this);
        tileManagers[TileType.Empty.toInt()] = new EmptyTileManager();
    }

    public TileType getTile(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return null;
        }

        return tiles[(y * width) + x];
    }

    public Vector2 getWorldPos() {
        return worldPos;
    }

    /**
     * This function spawns entities for tiles which contain entities
     * @return returns the player entity if one was spawned
     */
    public Player process(List<GameEntity> gameEntities) {
        Player player = null;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = y * width + x;

                GameEntity entity = tileManagers[tiles[index].toInt()].process(index, x, y, worldPos);

                if (entity != null) {
                    gameEntities.add(entity);

                }

                if (entity instanceof Player) {
                    if (player == null) {
                        player = (Player) entity;
                        this.currentPlayer = player;
                        Gdx.app.error("Level", "Found Player");
                    } else {
                        Gdx.app.error("Level", "More than one player found");
                    }
                }
            }
        }

        return player;
    }

    /**
     * Updates the logic for the entire level for the current frame.
     * This method iterates through every tile in the map grid and delegates the update logic
     * to the corresponding {@link TileManager} based on the tile's type.
     * It also updates the {@link LootManager} to check for collisions between the player
     * and collectible items.
     *
     * @param entities A list of all active {@link GameEntity} objects in the world.
     */
    public void update(List<GameEntity> entities) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = y * width + x;
                tileManagers[tiles[index].toInt()].update(entities, worldPos, x, y);
            }
        }

        if (this.currentPlayer != null) {
            lootManager.update(this.currentPlayer);
        }
    }

    /**
     * Renders the visual representation of the level.
     * This method iterates through the map grid and calls the {@code render} method of the
     * appropriate {@link TileManager} for each tile.
     * @param spriteBatch The LibGDX {@link SpriteBatch} used for drawing textures to the screen.
     */
    public void render(SpriteBatch spriteBatch) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int index = y * width + x;
                tileManagers[tiles[index].toInt()].render(spriteBatch, worldPos, x, y);
            }
        }

        lootManager.render(spriteBatch);
    }

    /**
     * Loads a level from a file using the LevelParser.
     * This static factory method constructs a new {@link Level} instance by parsing a level file
     * located in the map folder defined in {@link GameConfig}.
     *
     * @param texture The texture atlas to be used for rendering the level's tiles.
     * @param level   The filename of the level property file (e.g., "level-1.properties").
     * @return A new {@link Level} instance populated with the parsed map data.
     */
    public static Level load(Texture texture, String level) {
        LevelParser parser = new LevelParser(GameConfig.MAP_FOLDER + level);
        parser.parse();
        TileType levelData[] = parser.getLevelData();

        int width = parser.getWidth();
        int height = parser.getHeight();

        return new Level(texture, levelData, width, height);
    }

    public Player findPlayer() {
        return currentPlayer;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public TileType[] getTiles() {
        return this.tiles;
    }

    public LootManager getLootManager() {
        return lootManager;
    }

    public TrapManager getTrapManager() {
        return (TrapManager) tileManagers[TileType.Trap.toInt()];
    }
}
