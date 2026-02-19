package de.tum.cit.fop.maze.map;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import com.badlogic.gdx.graphics.Texture;

import de.tum.cit.fop.maze.utils.GameConfig;


/**
 * Procedurally generates random levels for the "Survival Mode" using a seed-based algorithm.
 * The generation process follows a "Room and Maze" architecture:
 * - Randomly places rectangular rooms ensuring they don't overlap.
 * - Fills the remaining empty space with winding corridors using a flood-fill approach.
 * - Identifies potential connection points between isolated regions (rooms and corridors)
 * and connects them to ensure the map is fully traversable (using a Union-Find algorithm).
 * - Removes dead ends and redundant walls to improve playability.
 * - Places the entry, exit, key, enemies, and traps based on defined density constants.
 */
public class LevelGenerator {
    private static final int DEFAULT_WIDTH = 31;
    private static final int DEFAULT_HEIGHT = 31;
    private static final int DEFAULT_MIN_ROOM_SIZE = 3;
    private static final int DEFAULT_MAX_ROOM_SIZE = 9;
    private static final int DEFAULT_ROOM_ATTEMPTS = 80;
    private static final double DEFAULT_EXTRA_CONNECTOR_CHANCE = 0.08;
    private static final double DEFAULT_ENEMY_DENSITY = 0.05;
    private static final double DEFAULT_TRAP_DENSITY = 0.03;
    private static final int DEFAULT_EXIT_COUNT = 1;

    private final long seed;
    private final Random random;
    private final Texture tileTexture;

    private final int width;
    private final int height;
    private final int minRoomSize;
    private final int maxRoomSize;
    private final int roomAttempts;
    private final double extraConnectorChance;
    private final double enemyDensity;
    private final double trapDensity;
    private final int exitCount;

    private TileType[] tiles;
    private int[] regions;
    private int currentRegion;
    private final List<Room> rooms;
    private boolean[] inRoom;

    /**
     * Constructs a new LevelGenerator with a specific seed and texture.
     *
     * @param seed        The random seed used for generation.
     * @param tileTexture The texture atlas used for the generated level's {@link de.tum.cit.fop.maze.map.TileMap}.
     */
    public LevelGenerator(long seed, Texture tileTexture) {
        this.seed = seed;
        this.random = new Random(seed);
        this.tileTexture = tileTexture != null ? tileTexture : new Texture(GameConfig.FILE_TILES);
        this.width = ensureOdd(DEFAULT_WIDTH);
        this.height = ensureOdd(DEFAULT_HEIGHT);
        this.minRoomSize = DEFAULT_MIN_ROOM_SIZE;
        this.maxRoomSize = DEFAULT_MAX_ROOM_SIZE;
        this.roomAttempts = DEFAULT_ROOM_ATTEMPTS;
        this.extraConnectorChance = DEFAULT_EXTRA_CONNECTOR_CHANCE;
        this.enemyDensity = DEFAULT_ENEMY_DENSITY;
        this.trapDensity = DEFAULT_TRAP_DENSITY;
        this.exitCount = DEFAULT_EXIT_COUNT;
        this.rooms = new ArrayList<>();
    }

    /**
     * Executes the generation pipeline to create a fully populated Level.
     * @return A new {@link Level} instance containing the generated map grid, entities, and logic.
     */
    public Level generate() {
        initLevelData();
        // Step 1 (Rooms and Mazes): carve out separate rectangular rooms.
        placeRooms(random);
        // Step 2: fill remaining space with maze corridors, each as its own region.
        carveMaze(random);
        // Step 3: connect regions so the dungeon is fully traversable.
        connectRegions(random);
        // Step 4: trim dead ends to reduce long skinny corridors.
        removeDeadEnds();
        // Step 5: strip interior wall blocks that don't shape the level silhouette.
        removeRedundantWalls();
        // Step 6: place entry and exit tiles in rooms.
        placeEntryAndExits(random);
        // Step 7: place a key in a room so exits can be unlocked.
        placeKey(random);
        // Step 8: sprinkle enemies and traps on remaining floor tiles.
        placeEnemiesAndTraps(random);

        return new Level(tileTexture, tiles, width, height);
    }

    private void initLevelData() {
        tiles = new TileType[width * height];
        regions = new int[width * height];
        inRoom = new boolean[width * height];
        for (int i = 0; i < tiles.length; i++) {
            tiles[i] = TileType.Wall;
            regions[i] = -1;
            inRoom[i] = false;
        }
        currentRegion = 0;
        rooms.clear();
    }

    private void placeRooms(Random random) {
        for (int i = 0; i < roomAttempts; i++) {
            int roomWidth = ensureOdd(randRange(random, minRoomSize, maxRoomSize));
            int roomHeight = ensureOdd(randRange(random, minRoomSize, maxRoomSize));

            int x = randomOdd(random, 1, width - roomWidth - 2);
            int y = randomOdd(random, 1, height - roomHeight - 2);

            if (x < 1 || y < 1) {
                continue;
            }

            Room room = new Room(x, y, roomWidth, roomHeight);
            if (intersectsAny(room)) {
                continue;
            }

            startRegion();
            carveRoom(room);
            rooms.add(room);
        }

        ensureMinimumRooms(2, random);
    }

    private void carveMaze(Random random) {
        for (int y = 1; y < height; y += 2) {
            for (int x = 1; x < width; x += 2) {
                if (getTileType(x, y) != TileType.Wall) {
                    continue;
                }
                startRegion();
                growMaze(x, y, random);
            }
        }
    }

    /**
     * Connects isolated regions (rooms and maze segments) to form a single continuous map.
     * @param random The random number generator.
     */
    private void connectRegions(Random random) {
        List<Connector> connectors = new ArrayList<>();
        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                if (getTileType(x, y) != TileType.Wall) {
                    continue;
                }
                Set<Integer> adjacentRegions = new HashSet<>();
                for (Direction dir : Direction.values()) {
                    int nx = x + dir.dx;
                    int ny = y + dir.dy;
                    if (!inBounds(nx, ny)) {
                        continue;
                    }
                    int region = regions[index(nx, ny)];
                    if (region != -1) {
                        adjacentRegions.add(region);
                    }
                }
                if (adjacentRegions.size() >= 2) {
                    connectors.add(new Connector(x, y, new ArrayList<>(adjacentRegions)));
                }
            }
        }

        Collections.shuffle(connectors, random);
        RegionUnion union = new RegionUnion(currentRegion);

        for (Connector connector : connectors) {
            int first = connector.regions.get(0);
            boolean connects = false;
            for (int region : connector.regions) {
                if (union.find(first) != union.find(region)) {
                    connects = true;
                    break;
                }
            }

            if (connects) {
                carve(connector.x, connector.y);
                regions[index(connector.x, connector.y)] = first;
                for (int region : connector.regions) {
                    union.union(first, region);
                }
            } else if (random.nextDouble() < extraConnectorChance) {
                carve(connector.x, connector.y);
                regions[index(connector.x, connector.y)] = first;
            }
        }
    }

    private void removeDeadEnds() {
        boolean removed = true;
        while (removed) {
            removed = false;
            for (int y = 1; y < height - 1; y++) {
                for (int x = 1; x < width - 1; x++) {
                    if (getTileType(x, y) == TileType.Wall) {
                        continue;
                    }
                    if (inRoom[index(x, y)]) {
                        continue;
                    }
                    int exits = 0;
                    for (Direction dir : Direction.values()) {
                        int nx = x + dir.dx;
                        int ny = y + dir.dy;
                        if (getTileType(nx, ny) != TileType.Wall) {
                            exits++;
                        }
                    }
                    if (exits <= 1) {
                        setTileType(x, y, TileType.Wall);
                        removed = true;
                    }
                }
            }
        }
    }

    private void removeRedundantWalls() {
        List<Point> toClear = new ArrayList<>();
        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                if (getTileType(x, y) != TileType.Wall) {
                    continue;
                }
                boolean touchesOpen = false;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        if (dx == 0 && dy == 0) {
                            continue;
                        }
                        TileType neighbor = getTileType(x + dx, y + dy);
                        if (neighbor != TileType.Wall) {
                            touchesOpen = true;
                            break;
                        }
                    }
                    if (touchesOpen) {
                        break;
                    }
                }
                if (!touchesOpen) {
                    toClear.add(new Point(x, y));
                }
            }
        }

        for (Point point : toClear) {
            setTileType(point.x, point.y, TileType.Empty);
        }
    }

    private void placeEntryAndExits(Random random) {
        if (rooms.isEmpty()) {
            return;
        }

        Room entryRoom = rooms.get(random.nextInt(rooms.size()));
        int entryX = randRange(random, entryRoom.x, entryRoom.x + entryRoom.width - 1);
        int entryY = randRange(random, entryRoom.y, entryRoom.y + entryRoom.height - 1);
        setTileType(entryX, entryY, TileType.Entry);

        List<Room> exitRooms = new ArrayList<>(rooms);
        exitRooms.remove(entryRoom);
        Collections.shuffle(exitRooms, random);

        int exitsToPlace = Math.min(exitCount, exitRooms.size());
        for (int i = 0; i < exitsToPlace; i++) {
            Room exitRoom = exitRooms.get(i);
            int exitX = randRange(random, exitRoom.x, exitRoom.x + exitRoom.width - 1);
            int exitY = randRange(random, exitRoom.y, exitRoom.y + exitRoom.height - 1);
            if (getTileType(exitX, exitY) == TileType.Entry) {
                continue;
            }
            setTileType(exitX, exitY, TileType.Exit);
        }
    }

    private void placeEnemiesAndTraps(Random random) {
        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                if (getTileType(x, y) != TileType.Floor) {
                    continue;
                }
                double roll = random.nextDouble();
                if (roll < enemyDensity) {
                    setTileType(x, y, TileType.Enemy);
                } else if (roll < enemyDensity + trapDensity) {
                    setTileType(x, y, TileType.Trap);
                }
            }
        }
    }

    private void placeKey(Random random) {
        if (rooms.isEmpty()) {
            return;
        }

        List<Room> keyRooms = new ArrayList<>(rooms);
        Collections.shuffle(keyRooms, random);
        for (Room room : keyRooms) {
            int keyX = randRange(random, room.x, room.x + room.width - 1);
            int keyY = randRange(random, room.y, room.y + room.height - 1);
            TileType tile = getTileType(keyX, keyY);
            if (tile == TileType.Floor) {
                setTileType(keyX, keyY, TileType.Key);
                return;
            }
        }
    }

    private void growMaze(int startX, int startY, Random random) {
        Deque<Point> cells = new ArrayDeque<>();
        carve(startX, startY);
        cells.push(new Point(startX, startY));

        while (!cells.isEmpty()) {
            Point cell = cells.peek();
            List<Direction> neighbors = new ArrayList<>(List.of(Direction.values()));
            Collections.shuffle(neighbors, random);

            boolean carved = false;
            for (Direction dir : neighbors) {
                int nx = cell.x + dir.dx * 2;
                int ny = cell.y + dir.dy * 2;
                if (!inBounds(nx, ny)) {
                    continue;
                }
                if (getTileType(nx, ny) != TileType.Wall) {
                    continue;
                }
                carve(cell.x + dir.dx, cell.y + dir.dy);
                carve(nx, ny);
                cells.push(new Point(nx, ny));
                carved = true;
                break;
            }

            if (!carved) {
                cells.pop();
            }
        }
    }

    private void carveRoom(Room room) {
        for (int y = room.y; y < room.y + room.height; y++) {
            for (int x = room.x; x < room.x + room.width; x++) {
                carve(x, y);
                inRoom[index(x, y)] = true;
            }
        }
    }

    private boolean intersectsAny(Room room) {
        for (Room other : rooms) {
            if (room.intersects(other)) {
                return true;
            }
        }
        for (int y = room.y - 1; y <= room.y + room.height; y++) {
            for (int x = room.x - 1; x <= room.x + room.width; x++) {
                if (!inBounds(x, y)) {
                    continue;
                }
                if (getTileType(x, y) != TileType.Wall) {
                    return true;
                }
            }
        }
        return false;
    }

    private Room centeredRoom() {
        int roomWidth = ensureOdd(Math.min(maxRoomSize, width - 4));
        int roomHeight = ensureOdd(Math.min(maxRoomSize, height - 4));
        int x = (width - roomWidth) / 2;
        int y = (height - roomHeight) / 2;
        return new Room(x, y, roomWidth, roomHeight);
    }

    private void ensureMinimumRooms(int minimumRooms, Random random) {
        if (rooms.size() >= minimumRooms) {
            return;
        }

        Room fallback = centeredRoom();
        if (!intersectsAny(fallback)) {
            startRegion();
            carveRoom(fallback);
            rooms.add(fallback);
        }

        if (rooms.size() >= minimumRooms) {
            return;
        }

        for (int y = 1; y < height - minRoomSize - 1; y += 2) {
            for (int x = 1; x < width - minRoomSize - 1; x += 2) {
                Room room = new Room(x, y, ensureOdd(minRoomSize), ensureOdd(minRoomSize));
                if (intersectsAny(room)) {
                    continue;
                }
                startRegion();
                carveRoom(room);
                rooms.add(room);
                if (rooms.size() >= minimumRooms) {
                    return;
                }
            }
        }
    }

    private void startRegion() {
        currentRegion++;
    }

    private void carve(int x, int y) {
        setTileType(x, y, TileType.Floor);
        regions[index(x, y)] = currentRegion;
    }

    private int index(int x, int y) {
        return y * width + x;
    }

    private boolean inBounds(int x, int y) {
        return x > 0 && y > 0 && x < width - 1 && y < height - 1;
    }

    private TileType getTileType(int x, int y) {
        return tiles[index(x, y)];
    }

    private void setTileType(int x, int y, TileType type) {
        tiles[index(x, y)] = type;
    }

    private int randRange(Random random, int min, int max) {
        if (max <= min) {
            return min;
        }
        return min + random.nextInt(max - min + 1);
    }

    private int randomOdd(Random random, int min, int max) {
        int value = randRange(random, min, max);
        if (value % 2 == 0) {
            if (value + 1 <= max) {
                value++;
            } else if (value - 1 >= min) {
                value--;
            }
        }
        return value;
    }

    private int ensureOdd(int value) {
        return value % 2 == 0 ? value - 1 : value;
    }

    private record Room(int x, int y, int width, int height) {
        boolean intersects(Room other) {
            return x <= other.x + other.width && x + width >= other.x
                    && y <= other.y + other.height && y + height >= other.y;
        }
    }

    private record Connector(int x, int y, List<Integer> regions) {
    }

    private record Point(int x, int y) {
    }

    private enum Direction {
        North(0, 1),
        South(0, -1),
        East(1, 0),
        West(-1, 0);

        private final int dx;
        private final int dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
    }

    /**
     * A helper class implementing the Union-Find (Disjoint Set) algorithm.
     * Used to efficiently track and merge connected regions of the map during generation.
     */
    private static class RegionUnion {
        private final int[] parent;

        RegionUnion(int size) {
            this.parent = new int[size + 1];
            for (int i = 0; i < parent.length; i++) {
                parent[i] = i;
            }
        }

        int find(int value) {
            if (parent[value] != value) {
                parent[value] = find(parent[value]);
            }
            return parent[value];
        }

        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA != rootB) {
                parent[rootB] = rootA;
            }
        }
    }
}
