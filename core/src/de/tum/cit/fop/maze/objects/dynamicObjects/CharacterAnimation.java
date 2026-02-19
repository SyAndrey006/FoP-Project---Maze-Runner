package de.tum.cit.fop.maze.objects.dynamicObjects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

/**
 * Handles sprite animations for dynamic game characters.
 * Manages splitting a sprite sheet into directional animations (Up, Down, Left, Right)
 * and retrieving the correct frame based on the character's movement velocity.
 *
 * @author Andrii Synelnyk
 */
public class CharacterAnimation {
    private final Animation<TextureRegion>[] animations;
    private float stateTime = 0f;
    private int currentDir = 0; // 0=Up, 1=Down, 2=Left, 3=Right

    /**
     * Constructs a new CharacterAnimation by slicing a texture into frames.
     * It assumes the texture contains a grid of characters, where each character consists of a 4x4 block of frames.
     *
     * @param texture       Texture (entire mobs.png file)
     * @param gridX         Character horizontal index (start index of 4*4 or 4*3 part)
     * @param gridY         Character vertical index (start index of 4*4 or 4*3 part)
     * @param frameWidth    Width of one frame (16px)
     * @param frameHeight   Height of one frame (16px or 32px)
     * @param frameDuration Animation speed (e.g. 0.15f)
     */
    public CharacterAnimation(Texture texture, int gridX, int gridY, int frameWidth, int frameHeight, float frameDuration) {
        animations = new Animation[4];

        // Since one character is a 4x4 frame block:
        // Indent X = (number on X) * (rames * frame width)
        int pixelOffsetX = gridX * (frameWidth * 4);
        // Indent Y = (Y number) * ( lines * frame height)
        int pixelOffsetY = gridY * (frameHeight * 4);

        // Create 4 animations (Up, Down, Left, Right, )
        for (int row = 0; row < 4; row++) {
            TextureRegion[] frames = new TextureRegion[4];

            for (int col = 0; col < 4; col++) {
                // Coordinate of a specific frame = Block Indent + Frame Position within the block
                int x = pixelOffsetX + (col * frameWidth);
                int y = pixelOffsetY + (row * frameHeight);

                frames[col] = new TextureRegion(texture, x, y, frameWidth, frameHeight);
            }

            animations[row] = new Animation<>(frameDuration, frames);
            animations[row].setPlayMode(Animation.PlayMode.LOOP);
        }
    }

    /**
     * Sets the play mode for all animations in this controller.
     * @param mode The LibGDX {@link Animation.PlayMode} to apply LOOP or NORMAL.
     */
    public void setPlayMode(Animation.PlayMode mode) {
        for (Animation<TextureRegion> anim : animations) {
            anim.setPlayMode(mode);
        }
    }

    /**
     * Gets the current animation frame based on velocity and elapsed time.
     * Automatically determines the direction (Up, Down, Left, Right) based on the velocity vector.
     * If the character is moving, it advances the animation time.
     * If idle, wait till animation is played and set to the start texture.
     *
     * @param vel The current velocity vector of the character.
     * @param dt  The time delta since the last frame.
     * @return The {@link TextureRegion} to draw for the current state.
     */
    public TextureRegion getFrame(Vector2 vel, float dt) {
        float currentSpeed = vel.len();

        // Priority of horizontal movement
        if (Math.abs(vel.x) > Math.abs(vel.y)) {
            if (vel.x < 0)
                currentDir = 2; // Left
            else if (vel.x > 0)
                currentDir = 3; // Right
        } else {
            if (vel.y < 0)
                currentDir = 1; // Down
            else if (vel.y > 0)
                currentDir = 0; // Up
        }

        Animation<TextureRegion> currentAnim = animations[currentDir];

        if (currentSpeed > 0.2f) {
            stateTime += dt;
            return currentAnim.getKeyFrame(stateTime, true);
        }
        else {
            int frameIndex = currentAnim.getKeyFrameIndex(stateTime);
            if (frameIndex == 1 || frameIndex == 3) {
                stateTime += dt;
            }
        }
        return currentAnim.getKeyFrame(stateTime, true);

    }

    /**
     * Retrieves a specific frame for a given direction and time.
     *
     * @param direction A string representing direction ("Up", "Down", "Left", "Right").
     * @param time      The state time to fetch the frame for.
     * @return The corresponding {@link TextureRegion}.
     */
    public TextureRegion getFrameByDirection(String direction, float time) {
        int dirIndex = 1; // Default Down

        // Mapping directions to sprite rows: 0=Up, 1=Down, 2=Left, 3=Right
        if (direction != null) {
            switch (direction) {
                case "Up":    dirIndex = 0; break;
                case "Down":  dirIndex = 1; break;
                case "Left":  dirIndex = 2; break;
                case "Right": dirIndex = 3; break;
            }
        }
        return animations[dirIndex].getKeyFrame(time, false);
    }
}
