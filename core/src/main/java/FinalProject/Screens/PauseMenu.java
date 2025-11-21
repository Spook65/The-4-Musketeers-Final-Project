package FinalProject.Screens;

import FinalProject.Main;
import FinalProject.Managers.TextureManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class PauseMenu {

    private final Main game;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;

    private final Texture pixel;
    private final Texture bg;
    private final Texture xIcon;

    private final BitmapFont font;

    private Rectangle boxBounds;
    private Rectangle mainMenuBounds;
    private Rectangle settingsBounds;
    private Rectangle exitBounds;
    private Rectangle closeBounds;

    public PauseMenu(Main game, OrthographicCamera camera) {
        this.game = game;
        this.camera = camera;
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

        param.size = 48;
        param.color = Color.WHITE;
        param.shadowColor = new Color(0, 0, 0, 0.8f);
        param.shadowOffsetX = 2;
        param.shadowOffsetY = 2;

        this.font = generator.generateFont(param);
        generator.dispose();

        setupLayout();
    }

    private void setupLayout() {
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        float boxW = w * 0.45f;
        float boxH = h * 0.50f;
        float boxX = w / 2f - boxW / 2f;
        float boxY = h / 2f - boxH / 2f;

        boxBounds = new Rectangle(boxX, boxY, boxW, boxH);

        float buttonW = boxW * 0.7f;
        float buttonH = 70f;
        float btnX = w / 2f - buttonW / 2f;
        float startY = boxY + boxH * 0.60f;
        float spacing = buttonH + 20f;

        mainMenuBounds = new Rectangle(btnX, startY, buttonW, buttonH);
        settingsBounds = new Rectangle(btnX, startY - spacing, buttonW, buttonH);
        exitBounds     = new Rectangle(btnX, startY - spacing * 2, buttonW, buttonH);

        closeBounds = new Rectangle(boxX + 15f, boxY + boxH - 55f, 40f, 40f);
    }

    public boolean render() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        batch.setColor(0, 0, 0, 0.55f);
        batch.draw(pixel, 0, 0, w, h);
        batch.setColor(1, 1, 1, 1);

        batch.draw(bg, boxBounds.x, boxBounds.y, boxBounds.width, boxBounds.height);

        drawButton("Main Menu", mainMenuBounds);
        drawButton("Settings", settingsBounds);
        drawButton("Exit Game", exitBounds);

        batch.draw(xIcon, closeBounds.x, closeBounds.y, closeBounds.width, closeBounds.height);

        batch.end();

        return handleInput();
    }

    private void drawButton(String text, Rectangle bounds) {
        batch.setColor(0.15f, 0.15f, 0.15f, 0.95f);
        batch.draw(pixel, bounds.x, bounds.y, bounds.width, bounds.height);

        batch.setColor(1f, 1f, 1f, 0.20f);
        batch.draw(pixel, bounds.x, bounds.y + bounds.height - 8, bounds.width, 8);

        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);
        if (bounds.contains(mouse.x, mouse.y)) {
            batch.setColor(1, 1, 1, 0.25f);
            batch.draw(pixel, bounds.x - 6, bounds.y - 6,
                bounds.width + 12, bounds.height + 12);
        }

        batch.setColor(1, 1, 1, 1);

        GlyphLayout layout = new GlyphLayout(font, text);
        float tx = bounds.x + bounds.width / 2f - layout.width / 2f;
        float ty = bounds.y + bounds.height / 2f + layout.height / 2f;
        font.draw(batch, layout, tx, ty);
    }

    private boolean handleInput() {
        if (!Gdx.input.justTouched()) return false;

        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);

        if (closeBounds.contains(mouse.x, mouse.y)) {
            return true;
        }

        if (mainMenuBounds.contains(mouse.x, mouse.y)) {
            game.setScreen(new MainScreen(game));
            return true;
        }

        if (settingsBounds.contains(mouse.x, mouse.y)) {
            game.setScreen(new SettingsScreen(game, game.getScreen()));
            return true;
        }

        if (exitBounds.contains(mouse.x, mouse.y)) {
            Gdx.app.exit();
        }

        return false;
    }

    public void dispose() {
        batch.dispose();
        font.dispose();
        pixel.dispose();
    }
}
