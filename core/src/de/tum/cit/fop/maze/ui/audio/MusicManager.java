package de.tum.cit.fop.maze.ui.audio;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import de.tum.cit.fop.maze.GameScreen;
import de.tum.cit.fop.maze.MenuScreen;
import de.tum.cit.fop.maze.screens.flow.GameOverScreen;
import de.tum.cit.fop.maze.screens.flow.StageClearedScreen;
import de.tum.cit.fop.maze.screens.flow.VictoryScreen;
import de.tum.cit.fop.maze.screens.settings.RemapKeys;
import de.tum.cit.fop.maze.screens.settings.SettingsScreen;
import de.tum.cit.fop.maze.screens.settings.SoundScreen;
import de.tum.cit.fop.maze.screens.flow.story.IntroScreen;
import de.tum.cit.fop.maze.screens.flow.story.OutroScreen;
import de.tum.cit.fop.maze.screens.statistics.AchievementsScreen;
import de.tum.cit.fop.maze.screens.statistics.LeaderboardScreen;
import de.tum.cit.fop.maze.screens.upgrades.Shop;
import de.tum.cit.fop.maze.screens.upgrades.SkillTree;

/**
 * Manages music: decides what music track to play based on the current screen.
 */
public class MusicManager {
    public MusicId recordState;
    public AssetManager assetManager;
    public Music music;


    private float masterVolume;
    private float musicVolume;

    /**
     * Constructor for music manager.
     * Initializes asset manager, recordState and volumes.
     *
     * @param assetManager is an instance of the asset manager.
     */
    public MusicManager(AssetManager assetManager){
        this.assetManager = assetManager;
        recordState = null;
        masterVolume = 1f;
        musicVolume = 0.7f;
    }

    /**
     * Plays music based on the received screen.
     *
     * @param screen is the new screen.
     */
    public void onScreenChanged(Screen screen){
        MusicId newRecordState = recordTrack(screen);

        if(screen instanceof AchievementsScreen) return;
        if(screen instanceof SettingsScreen) return;
        if(screen instanceof RemapKeys) return;
        if(screen instanceof GameOverScreen) return;
        if(screen instanceof Shop) return;
        if(screen instanceof SkillTree) return;
        if(screen instanceof StageClearedScreen) return;
        if(screen instanceof LeaderboardScreen) return;
        if(screen instanceof OutroScreen) return;
        if(screen instanceof SoundScreen) return;

        play(newRecordState);
    }

    /**
     * Return music id based on the received screen.
     *
     * @param screen is the new current screen.
     * @return music id.
     */
    private MusicId recordTrack(Screen screen){
        if(screen instanceof MenuScreen) return MusicId.MENU;
        if(screen instanceof GameScreen || screen instanceof IntroScreen) return MusicId.GAMEPLAY;
        if(screen instanceof VictoryScreen) return MusicId.VICTORY;
        return null;
    }

    /**
     * Plays music based on the received music id.
     *
     * @param newRecordState is the music id.
     */
    public void play(MusicId newRecordState) {
        if (newRecordState == null || newRecordState == recordState) return;

        recordState = newRecordState;

        if (music != null) music.stop();
        music = getMusic(recordState);
        music.play();
        music.setLooping(true);

        applyVolume();
    }

    /** Sets the master volume in the acceptable range [0, 1]. */
    public void setMasterVolume(float masterVolume) {
        this.masterVolume = clamp01(masterVolume);
        applyVolume();
    }

    /** Sets the music volume in the acceptable range [0, 1].
     * The volume is multiplied by the master. */
    public void setMusicVolume(float musicVolume) {
        this.musicVolume = clamp01(musicVolume);
        applyVolume();
    }

    /**
     * Applies the calculated effective music volume to the instance of music.
     */
    private void applyVolume() {
        if (music != null) {
            music.setVolume(getEffectiveMusicVolume());
        }
    }

    /**
     * makes sure the volume is within acceptable range.
     *
     * @param v is the volume.
     * @return clamped volume value.
     */
    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    /**
     * gets a music track from the asset manager based on the passed id.
     *
     * @param recordState is the passed id of a music track.
     * @return the music track itself.
     */
    private Music getMusic(MusicId recordState){
        return switch (recordState) {
            case MENU -> assetManager.get("music/intro.mp3", Music.class);
            case GAMEPLAY -> assetManager.get("music/gameplayx11.mp3", Music.class);
            case VICTORY -> assetManager.get("music/the_end.mp3", Music.class);
        };
    }

    /**
     * @return music volume
     */
    public float getMusicVolume() {
        return musicVolume;
    }

    /**
     * @return effective volume
     */
    public float getEffectiveMusicVolume() {
        return clamp01(masterVolume * musicVolume);
    }

}