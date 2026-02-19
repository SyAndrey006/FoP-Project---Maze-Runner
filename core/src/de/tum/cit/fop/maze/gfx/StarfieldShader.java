package de.tum.cit.fop.maze.gfx;

import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.Texture.TextureWrap;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.GL20;

/**
 * StarfieldShader
 * this renders the starfield background based on a shader from shadertoy
 */
public class StarfieldShader extends FullscreenShader {
    private static final int NOISE_SIZE = 256;
    private final Texture noiseTexture;
    private FrameBuffer fbo;
    private TextureRegion fboRegion;
    private int fboWidth = -1;
    private int fboHeight = -1;

    public StarfieldShader(String vertexSource, String fragmentSource) {
        super(vertexSource, fragmentSource);
        this.noiseTexture = createNoiseTexture();
    }

    public static float iTime = 0.0f;
    public static float iResolution[] = { 0.0f, 0.0f };

    public void bindUniforms() {
        super.shader.bind();
        super.shader.setUniformf("iTime", iTime);
        super.shader.setUniformf("iResolution", iResolution[0], iResolution[1], 0);
        noiseTexture.bind(0);
        super.shader.setUniformi("iChannel0", 0);
    }

    public void renderToFrameBuffer(int width, int height) {
        ensureFrameBuffer(width, height);
        fbo.begin();
        Gdx.gl.glViewport(0, 0, width, height);
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        bindUniforms();
        render();
        fbo.end();
    }

    public void drawFrameBuffer(SpriteBatch batch, int width, int height) {
        if (fboRegion == null) {
            return;
        }
        batch.draw(fboRegion, 0, 0, width, height);
    }

    private Texture createNoiseTexture() {
        Pixmap pm = new Pixmap(NOISE_SIZE, NOISE_SIZE, Pixmap.Format.RGBA8888);
        Random rng = new Random(1337);
        for (int y = 0; y < NOISE_SIZE; y++) {
            for (int x = 0; x < NOISE_SIZE; x++) {
                int v = rng.nextInt(256);
                pm.drawPixel(x, y, (v << 24) | (v << 16) | (v << 8) | 0xFF);
            }
        }
        Texture tex = new Texture(pm);
        pm.dispose();
        tex.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        tex.setWrap(TextureWrap.Repeat, TextureWrap.Repeat);
        return tex;
    }

    private void ensureFrameBuffer(int width, int height) {
        if (fbo != null && (width != fboWidth || height != fboHeight)) {
            fbo.dispose();
            fbo = null;
            fboRegion = null;
        }
        if (fbo == null) {
            fboWidth = width;
            fboHeight = height;
            fbo = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
            fboRegion = new TextureRegion(fbo.getColorBufferTexture());
            fboRegion.flip(false, true);
        }
    }

    public void dispose() {
        noiseTexture.dispose();
        if (fbo != null) {
            fbo.dispose();
            fbo = null;
            fboRegion = null;
        }
    }

}
