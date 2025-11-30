package FinalProject.Screens;

import FinalProject.Main;
import FinalProject.Managers.KeybindManager;
import FinalProject.Managers.SoundManager;
import FinalProject.Managers.TextureManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SettingsScreen implements Screen {

    private enum Tab { KEYBINDS, AUDIO }

    private final Main game;
    private final Screen previousScreen;

    private OrthographicCamera camera;
    private SpriteBatch batch;

    private Texture background;
    private Texture pixel;
    private BitmapFont titleFont;
    private BitmapFont font;

    private Tab currentTab = Tab.KEYBINDS;

    private Rectangle keybindTabBounds;
    private Rectangle audioTabBounds;
    private Rectangle backTabBounds;

    private static class KeybindEntry {
        String actionId;
        String label;
        Rectangle bounds;
    }
    private final List<KeybindEntry> keybindEntries = new ArrayList<>();
    private String rebindingAction = null;

    private Rectangle masterSliderBounds;
    private Rectangle musicSliderBounds;
    private Rectangle sfxSliderBounds;

    public SettingsScreen(Main game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch = new SpriteBatch();

        background = TextureManager.get("LoadingScreenBG");

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("Fonts/toxigenesis bd.otf"));

        FreeTypeFontGenerator.FreeTypeFontParameter titleParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParam.size = 72;
        titleParam.color = Color.WHITE;
        titleParam.shadowColor = new Color(0, 0, 0, 0.8f);
        titleParam.shadowOffsetX = 3;
        titleParam.shadowOffsetY = 3;

        FreeTypeFontGenerator.FreeTypeFontParameter fontParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        fontParam.size = 32;
        fontParam.color = Color.WHITE;
        fontParam.shadowColor = new Color(0, 0, 0, 0.7f);
        fontParam.shadowOffsetX = 2;
        fontParam.shadowOffsetY = 2;

        titleFont = generator.generateFont(titleParam);
        font = generator.generateFont(fontParam);

        generator.dispose();

        layoutUI();
    }

    private void layoutUI() {

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        float tabWidth = w * 0.18f;
        float tabHeight = 60f;
        float tabY = h - 160f;
        float margin = 30f;

        keybindTabBounds = new Rectangle(margin, tabY, tabWidth, tabHeight);
        audioTabBounds   = new Rectangle(margin + tabWidth + 20, tabY, tabWidth, tabHeight);
        backTabBounds    = new Rectangle(w - tabWidth - margin, tabY, tabWidth, tabHeight);

        keybindEntries.clear();
        float startX = w * 0.2f;
        float startY = h * 0.70f;
        float rowHeight = 60f;
        float colWidth = w * 0.6f;

        addKeybindEntry(KeybindManager.MOVE_UP,    "Move Up",    startX, startY, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.MOVE_DOWN,  "Move Down",  startX, startY - rowHeight, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.MOVE_LEFT,  "Move Left",  startX, startY - rowHeight * 2, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.MOVE_RIGHT, "Move Right", startX, startY - rowHeight * 3, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.INTERACT,   "Interact",   startX, startY - rowHeight * 4, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.INVENTORY,  "Inventory",  startX, startY - rowHeight * 5, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.PAUSE,      "Pause",      startX, startY - rowHeight * 6, colWidth, rowHeight);

        float sliderWidth = w * 0.4f;
        float sliderHeight = 20f;
        float sliderX = w * 0.3f;
        float audioStartY = h * 0.65f;
        float sliderSpacing = 80f;

        masterSliderBounds = new Rectangle(sliderX, audioStartY, sliderWidth, sliderHeight);
        musicSliderBounds  = new Rectangle(sliderX, audioStartY - sliderSpacing, sliderWidth, sliderHeight);
        sfxSliderBounds    = new Rectangle(sliderX, audioStartY - sliderSpacing * 2, sliderWidth, sliderHeight);
    }

    private void addKeybindEntry(String actionId, String label, float x, float y, float w, float h) {

        KeybindEntry e = new KeybindEntry();
        e.actionId = actionId;
        e.label = label;
        e.bounds = new Rectangle(x, y, w, h);
        keybindEntries.add(e);
    }

    @Override
    public void render(float delta) {

        handleInput();

        Gdx.gl.glClearColor(0,0,0,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        if (background != null) batch.draw(background, 0, 0, w, h);

        GlyphLayout titleLayout = new GlyphLayout(titleFont, "Settings");
        float tx = w / 2f - titleLayout.width / 2f;
        float ty = h - 40f;
        titleFont.draw(batch, titleLayout, tx, ty);

        drawTabs();

        switch (currentTab) {
            case KEYBINDS:
                drawKeybindsTab();
                break;
            case AUDIO:
                drawAudioTab();
                break;
        }

        batch.end();
    }

    private void drawTabs() {

        drawTab(keybindTabBounds, "Keybinds", currentTab == Tab.KEYBINDS);
        drawTab(audioTabBounds,   "Audio",    currentTab == Tab.AUDIO);
        drawTab(backTabBounds,    "Back",     false);
    }

    private void drawTab(Rectangle bounds, String label, boolean selected) {

        float alpha = selected ? 0.95f : 0.7f;

        batch.setColor(0.1f, 0.1f, 0.1f, alpha);
        batch.draw(pixel, bounds.x, bounds.y, bounds.width, bounds.height);

        batch.setColor(1f, 1f, 1f, 0.25f);
        batch.draw(pixel, bounds.x, bounds.y + bounds.height - 6, bounds.width, 6);

        batch.setColor(1,1,1,1);

        GlyphLayout layout = new GlyphLayout(font, label);
        float tx = bounds.x + bounds.width / 2f - layout.width / 2f;
        float ty = bounds.y + bounds.height / 2f + layout.height / 2f;
        font.draw(batch, layout, tx, ty);
    }

    private void drawKeybindsTab() {
        Map<String, Integer> bindings = KeybindManager.getAllBindings();

        for (KeybindEntry entry : keybindEntries) {
            boolean isRebinding = entry.actionId.equals(rebindingAction);
            drawKeybindRow(entry, bindings.get(entry.actionId), isRebinding);
        }

        if (rebindingAction != null) {

            String msg = "Press any key to bind. ESC to cancel.";
            GlyphLayout layout = new GlyphLayout(font, msg);
            float x = Gdx.graphics.getWidth() / 2f - layout.width / 2f;
            float y = 80;
            font.draw(batch, layout, x, y);
        }
    }

    private void drawKeybindRow(KeybindEntry entry, Integer keycode, boolean rebinding) {

        Rectangle r = entry.bounds;

        batch.setColor(0.1f, 0.1f, 0.1f, 0.85f);
        batch.draw(pixel, r.x, r.y, r.width, r.height);
        batch.setColor(1f,1f,1f,1f);

        GlyphLayout labelLayout = new GlyphLayout(font, entry.label);
        float labelX = r.x + 20;
        float labelY = r.y + r.height / 2f + labelLayout.height / 2f;
        font.draw(batch, labelLayout, labelX, labelY);

        float boxWidth = r.width * 0.4f;
        float boxX = r.x + r.width - boxWidth - 20;
        Rectangle box = new Rectangle(boxX, r.y + 10, boxWidth, r.height - 20);

        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);
        boolean hover = box.contains(mouse.x, mouse.y);

        batch.setColor(hover || rebinding ? 0.2f : 0.15f, 0.15f, 0.15f, 0.9f);
        batch.draw(pixel, box.x, box.y, box.width, box.height);
        batch.setColor(1f, 1f, 1f, 0.2f);
        batch.draw(pixel, box.x, box.y + box.height - 6, box.width, 6);
        batch.setColor(1f,1f,1f,1f);

        String keyText = rebinding ? "Press key..." :
            (keycode != null ? Input.Keys.toString(keycode) : "Unbound");
        GlyphLayout keyLayout = new GlyphLayout(font, keyText);
        float kx = box.x + box.width / 2f - keyLayout.width / 2f;
        float ky = box.y + box.height / 2f + keyLayout.height / 2f;
        font.draw(batch, keyLayout, kx, ky);
    }

    private void drawAudioTab() {

        float w = Gdx.graphics.getWidth();

        drawSliderWithLabel(masterSliderBounds, "Master Volume", SoundManager.getMasterVolume());
        drawSliderWithLabel(musicSliderBounds,  "Music Volume",  SoundManager.getMusicVolume());
        drawSliderWithLabel(sfxSliderBounds,    "SFX Volume",    SoundManager.getSfxVolume());

        font.getData().setScale(0.8f);
        String hint = "Click and drag the sliders to adjust volume levels.";
        GlyphLayout layout = new GlyphLayout(font, hint);
        font.draw(batch, layout,
            w / 2f - layout.width / 2f,
            sfxSliderBounds.y - 140);
        font.getData().setScale(1f);
    }

    private void drawSliderWithLabel(Rectangle slider, String label, float value) {
        GlyphLayout layout = new GlyphLayout(font, label);
        float lx = slider.x;
        float ly = slider.y + slider.height + 40;
        font.draw(batch, layout, lx, ly);

        batch.setColor(0.05f, 0.05f, 0.05f, 0.9f);
        batch.draw(pixel, slider.x, slider.y, slider.width, slider.height);

        batch.setColor(0.4f, 0.8f, 0.4f, 0.9f);
        batch.draw(pixel, slider.x, slider.y, slider.width * value, slider.height);

        batch.setColor(1,1,1,1);

        float thumbX = slider.x + slider.width * value - 8;
        batch.draw(pixel, thumbX, slider.y - 4, 16, slider.height + 8);
    }

    private void handleInput() {
        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);


        if (Gdx.input.justTouched()) {

            if (keybindTabBounds.contains(mouse.x, mouse.y)) {
                currentTab = Tab.KEYBINDS;
                rebindingAction = null;
            }
            else if (audioTabBounds.contains(mouse.x, mouse.y)) {
                currentTab = Tab.AUDIO;
                rebindingAction = null;
            }
            else if (backTabBounds.contains(mouse.x, mouse.y)) {
                game.setScreen(previousScreen);
                return;
            }
            else if (currentTab == Tab.KEYBINDS) {
                handleKeybindClick(mouse);
            }
        }



        if (currentTab == Tab.KEYBINDS && rebindingAction != null) {

            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                rebindingAction = null;
                return;
            }

            for (int key = 0; key < 256; key++) {
                if (Gdx.input.isKeyJustPressed(key)) {
                    KeybindManager.setKey(rebindingAction, key);
                    rebindingAction = null;
                    break;
                }
            }
        }

        if (currentTab == Tab.AUDIO && Gdx.input.isTouched()) {
            adjustAudioSliders(mouse.x, mouse.y);
        }
    }

    private void handleKeybindClick(Vector3 mouse) {
        for (KeybindEntry entry : keybindEntries) {
            Rectangle r = entry.bounds;

            float boxWidth = r.width * 0.4f;
            float boxX = r.x + r.width - boxWidth - 20;
            Rectangle box = new Rectangle(boxX, r.y + 10, boxWidth, r.height - 20);

            if (box.contains(mouse.x, mouse.y)) {
                rebindingAction = entry.actionId;
                break;
            }
        }
    }

    private void adjustAudioSliders(float mx, float my) {
        if (masterSliderBounds.contains(mx, my)) {
            float t = (mx - masterSliderBounds.x) / masterSliderBounds.width;
            SoundManager.setMasterVolume(MathUtils.clamp(t, 0f, 1f));
        }
        else if (musicSliderBounds.contains(mx, my)) {
            float t = (mx - musicSliderBounds.x) / musicSliderBounds.width;
            SoundManager.setMusicVolume(MathUtils.clamp(t, 0f, 1f));
        }
        else if (sfxSliderBounds.contains(mx, my)) {
            float t = (mx - sfxSliderBounds.x) / sfxSliderBounds.width;
            SoundManager.setSfxVolume(MathUtils.clamp(t, 0f, 1f));
        }
    }

    @Override public void resize(int width, int height) { camera.setToOrtho(false, width, height); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        titleFont.dispose();
        font.dispose();
        pixel.dispose();
    }
}
