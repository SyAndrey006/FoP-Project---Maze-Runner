package de.tum.cit.fop.maze.map;

/**
 * TileType
 * the different tile types that exist
 */
public enum TileType {
    Wall,
    Entry,
    Exit,
    Trap,
    Enemy,
    Key,
    Floor,
    Empty;

    /**
     * This is a convenience function to convert tile types to integers
     * 
     * @return a unique integer for this tile type
     */
    public int toInt() {
        int typeInt = switch (this) {
            case Wall -> 0;
            case Entry -> 1;
            case Exit -> 2;
            case Trap -> 3;
            case Enemy -> 4;
            case Key -> 5;
            case Floor -> 6; // Extremely large to allow for more tile types
            case Empty -> 7;
        };
        return typeInt;
    }

    /**
     * This is a convenience function to convert integers to tile types
     * 
     * @return a unique integer for this tile type
     */
    static TileType intToTileType(int typeInt) {
        TileType type = switch (typeInt) {
            case 0 -> Wall;
            case 1 -> Entry;
            case 2 -> Exit;
            case 3 -> Trap;
            case 4 -> Enemy;
            case 5 -> Key;
            case 6 -> Floor;
            case 7 -> Empty;
            default -> Floor;
        };
        return type;
    }

    /**
     * This function returns true when a tile should be collided with
     * 
     * @return whether this tile type is solid
     */
    public boolean isSolid() {
        return switch (this) {
            case Wall -> true;
            case Empty -> true;
            default -> false;
        };
    }
};
