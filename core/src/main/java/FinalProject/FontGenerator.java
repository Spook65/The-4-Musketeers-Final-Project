package FinalProject;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

public class FontGenerator {
    private static BitmapFont font;

    // I took this off
    public static BitmapFont getFont() {
        if (font == null) {
            // Load your TTF or OTF font
            FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(Gdx.files.internal("Fonts/rainyhearts.ttf"));

            // Set generation parameters
            FreeTypeFontParameter parameter = new FreeTypeFontParameter();
            parameter.size = 28;                  // Font size in pixels

            // Generate the BitmapFont from the TTF
            font = generator.generateFont(parameter);

            generator.dispose(); // clean up native memory
        }
        return font;
    }
}
