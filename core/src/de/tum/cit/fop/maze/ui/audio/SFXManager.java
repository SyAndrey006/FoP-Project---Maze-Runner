package de.tum.cit.fop.maze.ui.audio;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Sound;

/**
 * Manages sounds:
 * - what sound needs to be played,
 * - at what volume and pitch does it have to be played.
 */
public class SFXManager {

    Sound currentSound;

    AssetManager assetManager;

    SfxId sfxId;

    private float masterVolume = 1f;
    private float sfxVolume = 1f;

    /**
     * Constructor for SFX manager.
     * Initializes an asset manager.
     *
     * @param assetManager is an asset manager instance.
     */
    public SFXManager(AssetManager assetManager){
        this.assetManager = assetManager;
    }

    /**
     * Simple play at full volume.
     *
     * @param sfxId is the id of the sound to be played.
     * @return returns the ID of the played sound instance
     */
    public long play(SfxId sfxId){
        return play(sfxId, 1f, 1f);
    }

    /**
     * Simple play with a passed volume and pitched.
     *
     * @param sfxId is the id of the sound to be played.
     * @param volume is the volume of the sound to be played.
     * @param pitch is the pitch of the sound to be played.
     * @return returns the ID of the played sound instance
     */
    public long play(SfxId sfxId, float volume, float pitch){
        Sound s = getSound(sfxId);
        float effective = clamp01(volume) * masterVolume * sfxVolume;
        return s.play(effective, pitch, 0f);
    }

    /** Sets the master volume in the acceptable range [0, 1]. */
    public void setMasterVolume(float masterVolume) {
        this.masterVolume = clamp01(masterVolume);
    }

    /** Sets the SFX volume in the acceptable range [0, 1].
     * The volume is multiplied by the master. */
    public void setSfxVolume(float sfxVolume) {
        this.sfxVolume = clamp01(sfxVolume);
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
     * gets a sound from the asset manager based on the passed id.
     *
     * @param sfxId is an id of the sound.
     * @return the sound itself.
     */
    public Sound getSound(SfxId sfxId){

        return switch (sfxId){
            case LIFE_LOST -> assetManager.get("sfx/lifeLost.mp3", Sound.class);
            case CARD_PICKUP -> assetManager.get("sfx/card_pickup.ogg", Sound.class);
            case FREEZE -> assetManager.get("sfx/freeze.mp3", Sound.class);
            case BOUNCE -> assetManager.get("sfx/bounce.mp3", Sound.class);
            case GRAVITY -> assetManager.get("sfx/gravity.ogg", Sound.class);
            case GAME_OVER -> assetManager.get("sfx/gameover.mp3", Sound.class);
            case STAGE_CLEARED -> assetManager.get("sfx/stagecleared1.mp3", Sound.class);
            case HIT -> randomSaber();

            case FOOTSTEP_0 -> assetManager.get("sfx/footstep0.ogg", Sound.class);
            case FOOTSTEP_1 -> assetManager.get("sfx/footstep1.ogg", Sound.class);
            case FOOTSTEP_2 -> assetManager.get("sfx/footstep2.ogg", Sound.class);
            case FOOTSTEP_3 -> assetManager.get("sfx/footstep3.ogg", Sound.class);
            case FOOTSTEP_4 -> assetManager.get("sfx/footstep4.ogg", Sound.class);

        };

    }

    /**
     * Gets a random saber hit sound from the asset manager.
     *
     * @return a saber swing sound.
     */
    private Sound randomSaber(){
        int r = (int) (Math.random()*2);
        if(r == 0){
            System.out.println("SABER 1");
            return assetManager.get("sfx/saber1.mp3", Sound.class);
        }
        else{
            System.out.println("SABER 2");
            return assetManager.get("sfx/saber2.mp3", Sound.class);
        }
    }

    /**
     * @return master volume
     */
    public float getMasterVolume() {
        return masterVolume;
    }

    /**
     * @return sfx volume
     */
    public float getSfxVolume() {
        return sfxVolume;
    }

}
