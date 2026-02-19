package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.assets.AssetManager;
import de.tum.cit.fop.maze.ui.audio.MusicManager;
import de.tum.cit.fop.maze.ui.audio.SFXManager;

/**
 * Services class makes the game, asset manager, sfx manager and music manager globally available.
 */
public final class Services {
    public static Game game;
    public static AssetManager assetManager;
    public static SFXManager sfxManager;
    public static MusicManager musicManager;
}