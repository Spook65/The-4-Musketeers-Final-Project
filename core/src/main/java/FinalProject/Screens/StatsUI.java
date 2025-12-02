package FinalProject.Screens;

import FinalProject.Player.PlayerStats;
import FinalProject.Managers.TextureManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class StatsUI {

    private final OrthographicCamera camera;
    private final PlayerStats stats;

    private final SpriteBatch batch;
    private final Texture pixel;
    private final Texture bg;
    private final Texture xIcon;

    private final BitmapFont font;

    private Rectangle boxBounds;
    private Rectangle closeBounds;

    private boolean visible = false;

    public StatsUI(OrthographicCamera camera, PlayerStats stats) {
        this.camera = camera;
        this.stats = stats;

        this.batch = new SpriteBatch();

        this.bg = TextureManager.get("LoadingScreenBG");
        this.xIcon = TextureManager.get("Xicon");

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        this.pixel = new Texture(pm);
        pm.dispose();

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("Fonts/toxigenesis bd.otf"));

        FreeTypeFontGenerator.FreeTypeFontParameter param =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        param.size = 30;
        param.color = Color.WHITE;
        param.shadowColor = new Color(0, 0, 0, 0.85f);
        param.shadowOffsetX = 2;
        param.shadowOffsetY = 2;

        this.font = generator.generateFont(param);
        generator.dispose();

        setupLayout();
    }

    private void setupLayout() {
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        float boxW = w * 0.33f;
        float boxH = h * 0.40f;
        float boxX = w - boxW - 40;
        float boxY = h - boxH - 60;

        boxBounds = new Rectangle(boxX, boxY, boxW, boxH);
        closeBounds = new Rectangle(boxX + boxW - 50, boxY + boxH - 50, 40, 40);
    }

    public void toggle() { visible = !visible; }

    public void draw(SpriteBatch sb) {
        if (!visible) return;

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.draw(bg, boxBounds.x, boxBounds.y, boxBounds.width, boxBounds.height);
        batch.draw(xIcon, closeBounds.x, closeBounds.y, closeBounds.width, closeBounds.height);

        drawText("Player Stats", boxBounds.x + 115, boxBounds.y + boxBounds.height - 80);

        drawText("Strength:  " + stats.getStrength(),     boxBounds.x + 100, boxBounds.y + 245);
        drawText("Dexterity: " + stats.getDexterity(),    boxBounds.x + 100, boxBounds.y + 195);
        drawText("Charisma:  " + stats.getCharisma(),     boxBounds.x + 100, boxBounds.y + 145);
        drawText("Luck:      " + stats.getLuck(),         boxBounds.x + 100, boxBounds.y + 95);

        batch.end();

        handleInput();
    }

    private void drawText(String text, float x, float y) {
        GlyphLayout layout = new GlyphLayout(font, text);
        font.draw(batch, layout, x, y);
    }

    private void handleInput() {
        if (!Gdx.input.justTouched()) return;

        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);

        if (closeBounds.contains(mouse.x, mouse.y)) {
            visible = false;
        }
    }
}
