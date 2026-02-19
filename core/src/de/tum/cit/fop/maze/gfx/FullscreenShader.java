package de.tum.cit.fop.maze.gfx;

import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.g3d.Shader;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

/**
 * FullscreenShader
 * Convenicence class housing all the common data that are needed for a
 * fullscreen shader and some functions to make creation simpler
 */
public class FullscreenShader {
    private final float VERTICES[] = {
            -1.0f, 3.0f, 0,
            3.0f, -1.0f, 0,
            -1.0f, -1.0f, 0,
    };

    private final short INDICES[] = {
            0, 1, 2
    };

    protected ShaderProgram shader;

    private Mesh fullScreenTri;

    
    /**
     * Compiles and links the shader
     *
     * @param VertexSource
     * @param FragmentSource
     */
    public FullscreenShader(String VertexSource, String FragmentSource) {
        fullScreenTri = new Mesh(true, 3, 3, VertexAttribute.Position());
        shader = new ShaderProgram(VertexSource, FragmentSource);
        fullScreenTri.setVertices(VERTICES);
        fullScreenTri.setIndices(INDICES);
    };

    /**
     * renders the shader
     */
    public void render() {
        fullScreenTri.render(shader, GL30.GL_TRIANGLES);
    }
}
