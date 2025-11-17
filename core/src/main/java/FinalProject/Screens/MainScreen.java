package FinalProject.Screens;

import FinalProject.Main;
import FinalProject.Managers.SoundManager;
import FinalProject.Managers.TextureManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.Pixmap;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;


public class MainScreen implements Screen {

    private final Main game;

    private OrthographicCamera camera;
    private SpriteBatch batch;

    private BitmapFont titleFont;
    private BitmapFont buttonFont;

    private Texture background;

    // Pixel texture used for drawing UI backgrounds
    private Texture pixel;

    // Buttons
    private Rectangle startBounds;
    private Rectangle loadBounds;
    private Rectangle settingsBounds;
    private Rectangle exitBounds;

    // Hover animation
    private float startScale = 1f;
    private float loadScale = 1f;
    private float settingsScale = 1f;
    private float exitScale = 1f;

    public MainScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {

        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch = new SpriteBatch();

        background = TextureManager.get("MainScreenBG");

        // 🔥 CREATE 1×1 WHITE PIXEL IF NOT EXISTS
        if (TextureManager.get("pixel") == null) {
            Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pm.setColor(Color.WHITE);
            pm.fill();
            pixel = new Texture(pm);
            pm.dispose();
        } else {
            pixel = TextureManager.get("pixel");
        }

        // Generate fonts
        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("Fonts/toxigenesis bd.otf"));

        FreeTypeFontGenerator.FreeTypeFontParameter titleParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParam.size = 96;
        titleParam.color = Color.WHITE;
        titleParam.shadowColor = new Color(0,0,0,0.7f);
        titleParam.shadowOffsetX = 3;
        titleParam.shadowOffsetY = 3;

        FreeTypeFontGenerator.FreeTypeFontParameter buttonParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        buttonParam.size = 48;
        buttonParam.color = Color.WHITE;
        buttonParam.shadowColor = new Color(0,0,0,0.8f);
        buttonParam.shadowOffsetX = 2;
        buttonParam.shadowOffsetY = 2;

        titleFont = generator.generateFont(titleParam);
        buttonFont = generator.generateFont(buttonParam);

        generator.dispose();

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        float buttonWidth = w * 0.35f;
        float buttonHeight = 80f;
        float centerX = w / 2f - buttonWidth / 2f;
        float startY = h * 0.45f;
        float spacing = buttonHeight + 20f;

        startBounds    = new Rectangle(centerX, startY + spacing * 1.5f, buttonWidth, buttonHeight);
        loadBounds     = new Rectangle(centerX, startY + spacing * 0.5f, buttonWidth, buttonHeight);
        settingsBounds = new Rectangle(centerX, startY - spacing * 0.5f, buttonWidth, buttonHeight);
        exitBounds     = new Rectangle(centerX, startY - spacing * 1.5f, buttonWidth, buttonHeight);

        SoundManager.stopAll();
        SoundManager.play("main_menu_soundtrack");
    }

    @Override
    public void render(float delta) {
        update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        if (background != null) {
            batch.draw(background, 0, 0, w, h);
        }

        // Title
        String title = "Hide Yo Stuff";
        GlyphLayout layout = new GlyphLayout(titleFont, title);
        float tx = w/2f - layout.width/2f;
        float ty = h * 0.82f;
        titleFont.draw(batch, layout, tx, ty);

        drawButton("Start Game", startBounds, startScale);
        drawButton("Load Game", loadBounds, loadScale);
        drawButton("Settings", settingsBounds, settingsScale);
        drawButton("Exit", exitBounds, exitScale);

        batch.end();
    }

    // ----------------------------------------------------------
    // 🔥 BUTTON RENDERING WITHOUT ANY UI PNGs
    // Creates an embossed glossy look using pixel scaling + alpha
    // ----------------------------------------------------------
    private void drawButton(String text, Rectangle bounds, float scale) {

        float cx = bounds.x + bounds.width / 2f;
        float cy = bounds.y + bounds.height / 2f;

        // Embossed background
        batch.setColor(0.15f, 0.15f, 0.15f, 0.95f);
        batch.draw(pixel, bounds.x, bounds.y, bounds.width, bounds.height);

        // Top highlight
        batch.setColor(1f, 1f, 1f, 0.2f);
        batch.draw(pixel, bounds.x, bounds.y + bounds.height - 8, bounds.width, 8);

        // Hover glow effect
        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);

        if (bounds.contains(mouse.x, mouse.y)) {
            batch.setColor(1f, 1f, 1f, 0.25f);
            batch.draw(pixel, bounds.x - 6, bounds.y - 6, bounds.width + 12, bounds.height + 12);
        }

        batch.setColor(1, 1, 1, 1);

        GlyphLayout layout = new GlyphLayout(buttonFont, text);
        float textX = cx - layout.width * scale / 2f;
        float textY = cy + layout.height * scale / 2f;

        buttonFont.getData().setScale(scale);
        buttonFont.draw(batch, layout, textX, textY);
        buttonFont.getData().setScale(1f);
    }

    private void update(float delta) {

        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);

        boolean overStart    = startBounds.contains(mouse.x, mouse.y);
        boolean overLoad     = loadBounds.contains(mouse.x, mouse.y);
        boolean overSettings = settingsBounds.contains(mouse.x, mouse.y);
        boolean overExit     = exitBounds.contains(mouse.x, mouse.y);

        float speed = 10f * delta;

        startScale    = lerp(startScale,    overStart    ? 1.1f : 1f, speed);
        loadScale     = lerp(loadScale,     overLoad     ? 1.1f : 1f, speed);
        settingsScale = lerp(settingsScale, overSettings ? 1.1f : 1f, speed);
        exitScale     = lerp(exitScale,     overExit     ? 1.1f : 1f, speed);

        if (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {

            if (overStart) {
                game.showGameScreen();
            }
            else if (overLoad) {
                System.out.println("Load Game not implemented");
            }
            else if (overSettings) {
                System.out.println("Settings not implemented");
            }
            else if (overExit) {
                Gdx.app.exit();
            }
        }
    }

    private float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    @Override public void resize(int w, int h){ camera.setToOrtho(false, w, h); }
    @Override public void pause(){}
    @Override public void resume(){}
    @Override public void hide(){}

    @Override
    public void dispose() {
        batch.dispose();
        titleFont.dispose();
        buttonFont.dispose();
        if (pixel != null) pixel.dispose();
    }
}
