package de.tum.cit.fop.maze.screens.screenbuilder;

import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

/**
 * An action class for animation of a written text.
 * Works on the basis of a timed character reveal.
 */
public class TypewriterAction extends Action {
    private final Label label;
    private final String fullText; /**full text of the label to be revealed*/
    private final float charInterval; /**time needed to write a character*/


    private int idx = 0; /**represent the index of the last revealed character*/
    private float acc = 0f; /**the variable that accumulates time each frame*/

    /**
     * Constructor for the action.
     * Sets the initial text of the label to an empty string.
     *
     * @param label - the label this action is used on.
     * @param fullText - the full text to be revealed.
     * @param charInterval - the amount of time needed to write one character.
     */
    public TypewriterAction(Label label, String fullText, float charInterval) {
        this.label = label;
        this.fullText = fullText;
        this.charInterval = charInterval;
        label.setText("");
    }

    /**
     * Reveals characters in a label based on time passed since the last frame:
     * 1. Accumulates passed time in a variable "acc".
     * 2. Checks if the passed time exceeds the time per character and if not all characters have been revealed yet.
     * 3. Writes the needed amount of characters and reduces the accumulated time.
     *
     * @param delta - time passed since the last frame
     * @return - returns a boolean value which represents whether the action has finished or not.
     */
    @Override
    public boolean act(float delta) {
        acc += delta;
        while (acc >= charInterval && idx < fullText.length()) {
            acc -= charInterval;
            idx++;
            label.setText(fullText.substring(0, idx));
        }
        return idx >= fullText.length();
    }
}