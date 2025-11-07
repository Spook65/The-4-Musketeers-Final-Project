package FinalProject;

import FinalProject.Managers.TextureManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;


public final class UIUtilities {
    private static final float WINDOW_WIDTH = 1296;
    private static final float WINDOW_HEIGHT = 980;
    private static final BitmapFont font = FontGenerator.getFont(); // or load a custom one

    private static SpriteBatch spriteBatch;

    private UIUtilities(){} // Prevents instantiation.

    public static void init(SpriteBatch spriteBatch){
        if (UIUtilities.spriteBatch == null){
            UIUtilities.spriteBatch = spriteBatch;
        }
    }

    public static void drawPlayerProgressBar(Texture emptyBar, Texture fillBar, Vector2 position, float progress) {
        float emptyOffsetX = -12;
        float emptyOffsetY = 65;
        float fillOffsetX = emptyOffsetX + 9.75f;
        float fillOffsetY = emptyOffsetY + 12.5f;
        float fillBarWidth = fillBar.getWidth();
        float fillBarHeight = fillBar.getHeight();

        // Draw empty bar.
        spriteBatch.draw(emptyBar, position.x + emptyOffsetX, position.y + emptyOffsetY);

        // Draw fill bar.
        spriteBatch.draw(fillBar,
            position.x + fillOffsetX, position.y + fillOffsetY,
            0, 0,
            (int)(fillBarWidth * progress),
            (int)fillBarHeight);
    }

    public static void drawDialogueBox(String dialogue){
        Texture dialogueBox = TextureManager.get("UI-526");
        float dialoguePositionX = WINDOW_WIDTH / 9;
        float dialoguePositionY = -5;
        float boxWidth = dialogueBox.getWidth() * 15;
        float boxHeight = dialogueBox.getHeight() * 6;

        spriteBatch.draw(dialogueBox, dialoguePositionX, dialoguePositionY, boxWidth, boxHeight);

        float textPadding = 90f;
        float dialogueTextureBorder = 4;
        float textX = dialoguePositionX + textPadding + dialogueTextureBorder;
        float textY = dialoguePositionY + boxHeight - textPadding;

        float textAreaWidth = boxWidth - (textPadding * 2f);
        float textAreaHeight = boxHeight - (textPadding * 2f);

        GlyphLayout layout = new GlyphLayout();
        layout.setText(font, dialogue, Color.BLACK, textAreaWidth, Align.left, true);

        font.draw(spriteBatch, layout, textX, textY);
    }
    public static void drawLootSearchBox(Texture emptyBox, Vector2 boxPosition){

    }
}
