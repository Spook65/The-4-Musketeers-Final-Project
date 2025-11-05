package FinalProject.Interactions;

import FinalProject.UIUtilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public final class DialogueInteraction {
    private final String text;
    private String visibleText = "";
    private float timer = 0f;
    private float charsPerSecond = 40f;

    private static DialogueInteraction active;

    public static boolean isActive() { return active != null; }

    public static void start(String text) {
        if (active != null) return;
        active = new DialogueInteraction(text);
    }

    public static void close() { active = null; }

    public static void update(float delta) {
        if (active == null) return;

        active.timer += delta;
        int chars = Math.min(active.text.length(), (int)(active.timer * active.charsPerSecond));
        active.visibleText = active.text.substring(0, chars);
    }

    public static void draw(SpriteBatch spriteBatch) {
        if (active == null) return;
        UIUtilities.drawDialogueBox(spriteBatch, active.visibleText);
    }

    private DialogueInteraction(String text) { this.text = text; }
}
