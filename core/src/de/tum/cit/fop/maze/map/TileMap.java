package de.tum.cit.fop.maze.map;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class TileMap {
    private int tileHeight;
    private int tileWidth;
    private Texture texture;

    private final int numTiles;
    private final int height;
    private final int width;

    /**
     * Creates a Tilemap with tiles of width tileWidth and height tileHeight
     * 
     * @param texture
     * @param tileWidth
     * @param tileHeight
     * @throws Exception When texturewidth or height isn't a multiple of the
     *                   tilewidth or height
     * @author Ben Kirschniak
     */
    public TileMap(Texture texture, int tileWidth, int tileHeight) throws Exception {
        this.texture = texture;
        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;

        texture.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);

        int texture_width = this.texture.getWidth();
        int texture_height = this.texture.getHeight();
        if (texture_width % this.tileHeight != 0) {
            throw new Exception("Tilemap width isn't a multiple of the Tilewidth");
        }

        if (texture_height % this.tileHeight != 0) {
            throw new Exception("Tilemap height isn't a multiple of the Tileheight");
        }

        this.width = texture_width / this.tileWidth;
        this.height = texture_height / this.tileHeight;

        this.numTiles = this.width * this.height;
    }

    /**
     * Creates a Tilemap where tileWidth and tile Height are equal
     * 
     * @param texture
     * @param tileSize
     * @throws Exception When texture width or height isn't a multiple of the
     *                   tilesize
     * @author Ben Kirschniak
     */
    public TileMap(Texture texture, int tileSize) throws Exception {
        this(texture, tileSize, tileSize);
    }

    /**
     * Gets a texture region corresponding to the index of the texture in the
     * TileMap
     * 
     * @param index the index of the tile in the tilemap
     * @return null, if the index is outside of the sprite
     * @author Ben Kirschniak
     */
    public TextureRegion getTile(int index) {
        if (index >= numTiles || index < 0) {
            return null;
        }

        int indexY = index / width;
        int indexX = index % width;

        int originX = indexX * tileWidth;
        int originY = indexY * tileHeight;

        return new TextureRegion(texture, originX, originY, tileWidth, tileHeight);
    }

    /**
     * Gets a texture region corresponding to the x and y coordinate of the texture
     * in the TileMap
     * 
     * @param x the x position of the tile in the tilemap
     * @param y the y position of the tile in the tilemap
     * @return null, if the index is outside of the sprite
     * @author Ben Kirschniak
     */
    public TextureRegion getTile(int x, int y) {
        int index = (y * width + x);
        return this.getTile(index);
    }
}
