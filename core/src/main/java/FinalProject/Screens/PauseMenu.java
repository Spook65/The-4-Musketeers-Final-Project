package FinalProject.Screens;

import FinalProject.Main;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class PauseMenu {

    private final Main game;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;

    private final Texture pixel;
    private final BitmapFont font;

    private Rectangle boxBounds;
    private Rectangle mainMenuBounds;
    private Rectangle settingsBounds;
    private Rectangle exitBounds;
    private Rectangle closeBounds;   // X button

    public PauseMenu(Main game, OrthographicCamera camera) {
        this.game = game;
        this.camera = camera;
        this.batch = new SpriteBatch();

        // 1×1 white pixel for all drawing
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        this.pixel = new Texture(pm);
        pm.dispose();

        this.font = new BitmapFont();
        this.font.setColor(Color.WHITE);

        setupLayout();
    }

    private void setupLayout() {
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        float boxW = w * 0.4f;
        float boxH = h * 0.45f;
        float boxX = w / 2f - boxW / 2f;
        float boxY = h / 2f - boxH / 2f;

        boxBounds = new Rectangle(boxX, boxY, boxW, boxH);

        float buttonW = boxW * 0.7f;
        float buttonH = 60f;

        float btnX = w / 2f - buttonW / 2f;
        float startY = boxY + boxH * 0.55f;
        float spacing = buttonH + 20f;

        mainMenuBounds = new Rectangle(btnX, startY, buttonW, buttonH);
        settingsBounds = new Rectangle(btnX, startY - spacing, buttonW, buttonH);
        exitBounds     = new Rectangle(btnX, startY - spacing * 2, buttonW, buttonH);

        // X in the top-left corner of the pause box
        float xSize = 32f;
        closeBounds = new Rectangle(
            boxX + 10f,
            boxY + boxH - xSize - 10f,
            xSize,
            xSize
        );
    }

    /**
     * Renders the pause overlay and menu.
     * @return true if the pause menu should close (X clicked), false otherwise.
     */
    public boolean render() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        // Fade the background
        batch.setColor(0, 0, 0, 0.55f);
        batch.draw(pixel, 0, 0, w, h);

        // Pause window (embossed panel)
        batch.setColor(0.08f, 0.08f, 0.08f, 0.95f);
        batch.draw(pixel, boxBounds.x, boxBounds.y, boxBounds.width, boxBounds.height);

        // Top highlight line on the box
        batch.setColor(1f, 1f, 1f, 0.15f);
        batch.draw(pixel,
            boxBounds.x,
            boxBounds.y + boxBounds.height - 6f,
            boxBounds.width,
            6f);

        batch.setColor(1, 1, 1, 1);

        // Buttons
        drawButton("Main Menu", mainMenuBounds);
        drawButton("Settings", settingsBounds);
        drawButton("Exit Game", exitBounds);

        // Draw X box
        drawXButton();

        batch.end();

        // Handle clicks and return whether we should close
        return handleInput();
    }

    private void drawButton(String text, Rectangle bounds) {
        // Base button
        batch.setColor(0.15f, 0.15f, 0.15f, 0.95f);
        batch.draw(pixel, bounds.x, bounds.y, bounds.width, bounds.height);

        // Top highlight
        batch.setColor(1f, 1f, 1f, 0.2f);
        batch.draw(pixel,
            bounds.x,
            bounds.y + bounds.height - 6f,
            bounds.width,
            6f);

        // Hover glow
        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);

        if (bounds.contains(mouse.x, mouse.y)) {
            batch.setColor(1f, 1f, 1f, 0.25f);
            batch.draw(pixel,
                bounds.x - 4,
                bounds.y - 4,
                bounds.width + 8,
                bounds.height + 8);
        }

        batch.setColor(1, 1, 1, 1);

        // Text centered
        GlyphLayout layout = new GlyphLayout(font, text);
        float tx = bounds.x + bounds.width / 2f - layout.width / 2f;
        float ty = bounds.y + bounds.height / 2f + layout.height / 2f;

        font.draw(batch, layout, tx, ty);
    }

    private void drawXButton() {
        // Small square background
        batch.setColor(0.2f, 0.1f, 0.1f, 0.95f);
        batch.draw(pixel, closeBounds.x, closeBounds.y, closeBounds.width, closeBounds.height);
        batch.setColor(1, 1, 1, 1);

        // "X" text inside
        GlyphLayout layout = new GlyphLayout(font, "X");
        float tx = closeBounds.x + closeBounds.width / 2f - layout.width / 2f;
        float ty = closeBounds.y + closeBounds.height / 2f + layout.height / 2f;

        font.draw(batch, layout, tx, ty);
    }

    private boolean handleInput() {
        boolean closePauseMenu = false;

        if (Gdx.input.justTouched()) {
            Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(mouse);

            // X → close pause menu (resume game)
            if (closeBounds.contains(mouse.x, mouse.y)) {
                closePauseMenu = true;
            }
            // Main Menu
            else if (mainMenuBounds.contains(mouse.x, mouse.y)) {
                game.setScreen(new MainScreen(game));
            }
            // Settings
            else if (settingsBounds.contains(mouse.x, mouse.y)) {
                System.out.println("Settings menu not implemented yet.");
            }
            // Exit
            else if (exitBounds.contains(mouse.x, mouse.y)) {
                Gdx.app.exit();
            }
        }

        return closePauseMenu;
    }

    public void dispose() {
        batch.dispose();
        font.dispose();
        pixel.dispose();
    }
}
