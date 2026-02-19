package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;

public class CameraSingleton {
    private static OrthographicCamera INSTANCE;

    /**
     * Retrieves the single instance of the camera, creating it if it does not exist.
     * On the first call (lazy initialization), it constructs an {@link OrthographicCamera}
     * with a viewport width of 32 units and a height calculated based on the current
     * screen aspect ratio.
     *
     * @return The global {@link OrthographicCamera} instance.
     */
    public static OrthographicCamera getInstance() {
        if (INSTANCE != null) {
            return INSTANCE;
        }
        int viewHeight = Gdx.graphics.getHeight();
        int viewWidth = Gdx.graphics.getWidth();

        INSTANCE = new OrthographicCamera(32, 32 * (viewHeight / viewWidth));
        INSTANCE.setToOrtho(false);
        return INSTANCE;
    }
}
