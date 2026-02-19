package de.tum.cit.fop.maze.objects.dynamicObjects.player;

import com.badlogic.gdx.InputProcessor;


/**
 * PlayerInputProcessor
 * This is used to tell the player what keys have been pressed down and released
 */
public class PlayerInputProcessor implements InputProcessor {
    private final Player player;

    public PlayerInputProcessor(Player player) {
        this.player = player;
    }

	@Override
	public boolean keyDown(int keycode) {
        player.keyDown(keycode);
        return true;
	}

	@Override
	public boolean keyUp(int keycode) {
        player.keyUp(keycode);
        return true;
	}

	@Override
	public boolean keyTyped(char character) {
        return false;
	}

	@Override
	public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        return false;
	}

	@Override
	public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return false;
	}

	@Override
	public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
	}

	@Override
	public boolean touchDragged(int screenX, int screenY, int pointer) {
        return false;
	}

	@Override
	public boolean mouseMoved(int screenX, int screenY) {
        return false;
	}

	@Override
	public boolean scrolled(float amountX, float amountY) {
        return false;
	}

};
