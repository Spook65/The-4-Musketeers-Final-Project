package FinalProject.Systems;

import FinalProject.UIUtilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public final class DialogueSystem {
    private static boolean open = false;
    private static String fullText = "";
    private static String visibleText = "";
    private static float timer = 0f;
    private static float charsPerSecond = 40f;
    private static Runnable onClose = null;

    private DialogueSystem() {}

    public static void start(String text) {
        fullText = (text != null) ? text : "";
        visibleText = "";
        timer = 0f;
        open = true;
    }

    public static void setOnClose(Runnable r) {
        onClose = r;
    }

    public static void close() {
        open = false;
        if (onClose != null) {
            onClose.run();
            onClose = null; // reset after running so it doesn't repeat
        }
    }

    public static boolean isOpen() {
        return open;
    }

    public static boolean isDialogueActive() {
        return open;
    }

    /** True if dialogue is still typing (not fully visible yet) */
    public static boolean isTyping() {
        return open && visibleText.length() < fullText.length();
    }

    public static void update(float delta) {
        if (!open) return;

        timer += delta;
        int chars = Math.min(fullText.length(), (int)(timer * charsPerSecond));
        visibleText = fullText.substring(0, chars);
    }

    public static void draw(SpriteBatch sb) {
        if (!open) return;
        // Assumes your UIUtilities draws the box and text with the *already begun* batch.
        UIUtilities.drawDialogueBox(visibleText, sb);
    }
}
