package de.tum.cit.fop.maze.utils;

/**
 * Holds global game constants such as scales, viewport sizes, hitbox values, and asset/save file paths.
 */
public class GameConfig {
//     in how many times we upscale the picture, make sure it's always an integer
    public static final float UNIT_SCALE = 1.0f;
    public static final float LOOT_SCALE = UNIT_SCALE / 4f;
    public static final float SCALE = UNIT_SCALE / 16.0f;

    public static final float VIEWPORT_WIDTH = 10 * UNIT_SCALE;
    public static final float VIEWPORT_HEIGHT = 10 * UNIT_SCALE;

    public static final float ENEMY_SPEED = 1.0f;
    public static final float ENEMY_SPRINT_SPEED = ENEMY_SPEED * 2.5f;

    /*
        Legs hitbox
     */
    public static final float HITBOX_WIDTH = 12 * SCALE; // Legs: 12 pixels in width
    public static final float HITBOX_HEIGHT = 6 * SCALE; // Legs: 6 pixels in height
    public static final float PLAYER_HITBOX_OFFSET_X = ((16 - 12) / 2f) * SCALE; // offset the hitbox for the legs
    public static final float PLAYER_HITBOX_OFFSET_Y = 5 *  SCALE; // offset the hitbox for the legs

    public static final float ATTACK_HITBOX_WIDTH = 20 * SCALE;
    public static final float ATTACK_HITBOX_HEIGHT = 14 * SCALE;

    /*
        Hitbox only for an enemies
     */
    public static final float ENEMY_HITBOX_WIDTH = 10 * SCALE; // Legs: 10 pixels in width
    public static final float ENEMY_HITBOX_HEIGHT = 6 * SCALE; // Legs: 6 pixels in height
    public static final float ENEMY_HITBOX_OFFSET_X = 3 * SCALE; // offset the hitbox for the legs
    public static final float ENEMY_HITBOX_OFFSET_Y = 0 * SCALE; // offset the hitbox for the legs

    public static final String MAP_FOLDER = "maps/";
    public static final String FILE_TILES   = "textures/maze/tiles.png";
    public static final String FILE_CHARACTER = "textures/player/character.png";
    public static final String FILE_SHIELD = "textures/player/shield.png";
    public static final String FILE_MOBS = "textures/mobs/mobs.png";
    public static final String FILE_LOOT = "textures/loot/loot.png";
    public static final String FILE_TRAPS = "textures/maze/traps.png";
    public static final String FILE_ACHIEVEMENTS = "textures/achievements/achievements.png";


    public static final String WORLD_SAVE_FILE = "/core/src/de/tum/cit/fop/maze//save/savedJson/save_world.json";
    public static final String SURVIVAL_WORLD_SAVE_FILE = "/core/src/de/tum/cit/fop/maze//save/savedJson/save_survival_world.json";
    public static final String CONTROLS_FILE = "/core/src/de/tum/cit/fop/maze//save/savedJson/controls.json";
    public static final String ACHIEVEMENTS_FILE = "/core/src/de/tum/cit/fop/maze//save/savedJson/achievements.json";
    public static final String LEADERBOARD_FILE = "/core/src/de/tum/cit/fop/maze//save/savedJson/leaderboard.json";

    //easy level names
    public static final String MAP_PROCEDURAL = "PROCEDURAL_GENERATED";

    public static final String CRAFTACULAR_UI_JSON = "craft/craftacular-ui.json";


    public static final float UI_W = 1920f;
    public static final float UI_H = 1080f;

    public static final String AUTOSAVE_INFORMATION = "/core/src/de/tum/cit/fop/maze//save/savedJson/autosave.json";

    public GameConfig() {}
}
