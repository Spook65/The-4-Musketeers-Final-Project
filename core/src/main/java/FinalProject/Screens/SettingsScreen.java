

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

    private enum Tab { KEYBINDS, AUDIO, HOW_TO_PLAY }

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
    private Rectangle howToPlayTabBounds;
    private Rectangle backTabBounds;

    private Rectangle page1Button;
    private Rectangle page2Button;
    private int howToPlayPage = 1;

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

        FreeTypeFontGenerator.FreeTypeFontParameter titleParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParam.size = 72;
        titleParam.color = Color.WHITE;
        titleParam.shadowColor = new Color(0,0,0,0.8f);
        titleParam.shadowOffsetX = 3;
        titleParam.shadowOffsetY = 3;

        FreeTypeFontGenerator.FreeTypeFontParameter fontParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        fontParam.size = 32;
        fontParam.color = Color.WHITE;
        fontParam.shadowColor = new Color(0,0,0,0.7f);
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
        howToPlayTabBounds = new Rectangle(margin + tabWidth * 2 + 40, tabY, tabWidth, tabHeight);
        backTabBounds      = new Rectangle(w - tabWidth - margin, tabY, tabWidth, tabHeight);

        float btnW = 180f;
        float btnH = 55f;
        float btnY = 110f;
        float cx = w / 2f;

        page1Button = new Rectangle(cx - btnW - 20, btnY, btnW, btnH);
        page2Button = new Rectangle(cx + 20, btnY, btnW, btnH);

        keybindEntries.clear();

        float startX = w * 0.2f;
        float startY = h * 0.70f;
        float rowHeight = 60f;
        float colWidth = w * 0.6f;

        addKeybindEntry(KeybindManager.MOVE_UP, "Move Up", startX, startY, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.MOVE_DOWN, "Move Down", startX, startY-rowHeight, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.MOVE_LEFT, "Move Left", startX, startY-rowHeight*2, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.MOVE_RIGHT, "Move Right", startX, startY-rowHeight*3, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.INTERACT, "Interact", startX, startY-rowHeight*4, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.INVENTORY, "Inventory", startX, startY-rowHeight*5, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.PAUSE, "Pause", startX, startY-rowHeight*6, colWidth, rowHeight);
        addKeybindEntry(KeybindManager.STATS, "Stats", startX, startY-rowHeight*7, colWidth, rowHeight);


        float sliderWidth = w * 0.4f;
        float sliderHeight = 20f;
        float sliderX = w * 0.3f;
        float audioStartY = h * 0.65f;
        float sliderSpacing = 80f;

        masterSliderBounds = new Rectangle(sliderX, audioStartY, sliderWidth, sliderHeight);
        musicSliderBounds  = new Rectangle(sliderX, audioStartY-sliderSpacing, sliderWidth, sliderHeight);
        sfxSliderBounds    = new Rectangle(sliderX, audioStartY-sliderSpacing*2, sliderWidth, sliderHeight);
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

        if (background != null)
            batch.draw(background, 0, 0, w, h);

        GlyphLayout titleLayout = new GlyphLayout(titleFont, "Settings");
        titleFont.draw(batch, titleLayout, w/2f - titleLayout.width/2f, h - 40);

        drawTabs();

        switch (currentTab) {
            case KEYBINDS: drawKeybindsTab(); break;
            case AUDIO: drawAudioTab(); break;
            case HOW_TO_PLAY: drawHowToPlayTab(); break;
        }

        batch.end();
    }

    private void drawTabs() {
        drawTab(keybindTabBounds, "Keybinds", currentTab == Tab.KEYBINDS);
        drawTab(audioTabBounds, "Audio", currentTab == Tab.AUDIO);
        drawTab(howToPlayTabBounds, "How To Play", currentTab == Tab.HOW_TO_PLAY);
        drawTab(backTabBounds, "Back", false);
    }

    private void drawTab(Rectangle b, String text, boolean selected) {

        batch.setColor(0.1f,0.1f,0.1f, selected ? 0.95f : 0.7f);
        batch.draw(pixel, b.x, b.y, b.width, b.height);

        batch.setColor(1,1,1,0.25f);
        batch.draw(pixel, b.x, b.y+b.height-6, b.width, 6);

        batch.setColor(1,1,1,1);

        GlyphLayout gl = new GlyphLayout(font, text);
        font.draw(batch, gl,
            b.x + b.width/2 - gl.width/2,
            b.y + b.height/2 + gl.height/2);
    }


    private void drawKeybindsTab() {
        Map<String,Integer> bindings = KeybindManager.getAllBindings();

        for (KeybindEntry e : keybindEntries) {
            boolean reb = (rebindingAction != null && rebindingAction.equals(e.actionId));
            drawKeybindRow(e, bindings.get(e.actionId), reb);
        }

        if (rebindingAction != null) {
            GlyphLayout gl = new GlyphLayout(font, "Press any key to bind. ESC to cancel.");
            font.draw(batch, gl,
                Gdx.graphics.getWidth()/2f - gl.width/2f,
                80);
        }
    }

    private void drawKeybindRow(KeybindEntry entry, Integer keycode, boolean rebinding) {

        Rectangle r = entry.bounds;

        batch.setColor(0.1f,0.1f,0.1f,0.85f);
        batch.draw(pixel, r.x, r.y, r.width, r.height);

        batch.setColor(1,1,1,1);

        GlyphLayout ll = new GlyphLayout(font, entry.label);
        font.draw(batch, ll, r.x+20, r.y+r.height/2 + ll.height/2);

        float bw = r.width * 0.4f;
        Rectangle box = new Rectangle(r.x+r.width-bw-20, r.y+10, bw, r.height-20);

        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);

        boolean hover = box.contains(mouse.x, mouse.y);

        batch.setColor(hover || rebinding ? 0.2f : 0.15f, 0.15f, 0.15f, 0.9f);
        batch.draw(pixel, box.x, box.y, box.width, box.height);

        batch.setColor(1,1,1,0.2f);
        batch.draw(pixel, box.x, box.y+box.height-6, box.width, 6);

        batch.setColor(1,1,1,1);

        String keyText = rebinding ? "Press key..." :
            (keycode != null ? Input.Keys.toString(keycode) : "Unbound");

        GlyphLayout kl = new GlyphLayout(font, keyText);
        font.draw(batch, kl,
            box.x + box.width/2 - kl.width/2,
            box.y + box.height/2 + kl.height/2);
    }


    private void drawAudioTab() {

        float w = Gdx.graphics.getWidth();

        drawSliderWithLabel(masterSliderBounds, "Master Volume", SoundManager.getMasterVolume());
        drawSliderWithLabel(musicSliderBounds, "Music Volume", SoundManager.getMusicVolume());
        drawSliderWithLabel(sfxSliderBounds, "SFX Volume", SoundManager.getSfxVolume());

        font.getData().setScale(0.8f);

        GlyphLayout gl = new GlyphLayout(font, "Click and drag the sliders to adjust volume.");
        font.draw(batch, gl, w/2f - gl.width/2f, sfxSliderBounds.y - 140);

        font.getData().setScale(1f);
    }

    private void drawSliderWithLabel(Rectangle slider, String label, float value) {

        GlyphLayout gl = new GlyphLayout(font, label);
        font.draw(batch, gl, slider.x, slider.y + slider.height + 40);

        batch.setColor(0.05f,0.05f,0.05f,0.9f);
        batch.draw(pixel, slider.x, slider.y, slider.width, slider.height);

        batch.setColor(0.4f,0.8f,0.4f,0.9f);
        batch.draw(pixel, slider.x, slider.y, slider.width * value, slider.height);

        batch.setColor(1,1,1,1);

        float thumbX = slider.x + slider.width * value - 8;
        batch.draw(pixel, thumbX, slider.y - 4, 16, slider.height + 8);
    }


    private void drawHowToPlayTab() {

        float w = Gdx.graphics.getWidth();
        float startY = Gdx.graphics.getHeight() * 0.70f;

        String[] page1 = {
            "Movement:",
            "   - W / Arrow Up : Move Up",
            "   - S / Arrow Down : Move Down",
            "   - A / Arrow Left : Move Left",
            "   - D / Arrow Right : Move Right",
            "",
            "Interact:",
            "   - E : Talk, Pickup, Search, Open Doors",
            "",
            "Inventory/Stats:",
            "   - I : Open/Close Inventory",
            "   - C : View Stats",
            ""
        };

        String[] page2 = {
            "Pause Menu:",
            "   - ESC : Pause Game",
            "",
            "Combat:",
            "   - Left Click : Shoot",
            "   - Bullets cost stamina",
            "",
            "Shops:",
            "   - Talk to shop NPC to Buy/Sell/Upgrade",
            "",
            "Saving:",
            "   - Game auto-saves on pause or screen change"
        };

        String[] activePage = (howToPlayPage == 1) ? page1 : page2;

        float y = startY;

        for (String line : activePage) {
            GlyphLayout gl = new GlyphLayout(font, line);
            font.draw(batch, gl, w * 0.15f, y);
            y -= 40;
        }

        drawPageButton(page1Button, "Page 1", howToPlayPage == 1);
        drawPageButton(page2Button, "Page 2", howToPlayPage == 2);
    }

    private void drawPageButton(Rectangle r, String label, boolean selected) {

        batch.setColor( selected ? new Color(0.3f,0.7f,0.3f,1f) : new Color(0.2f,0.2f,0.2f,1f) );
        batch.draw(pixel, r.x, r.y, r.width, r.height);

        batch.setColor(1,1,1,0.25f);
        batch.draw(pixel, r.x, r.y+r.height-6, r.width, 6);

        batch.setColor(1,1,1,1);

        GlyphLayout gl = new GlyphLayout(font, label);
        font.draw(batch, gl,
            r.x + r.width/2 - gl.width/2,
            r.y + r.height/2 + gl.height/2);
    }

    public void forceHowToPlayTab() {
        currentTab = Tab.HOW_TO_PLAY;
    }



    private void handleInput() {

        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);

        if (Gdx.input.justTouched()) {

            if (keybindTabBounds.contains(mouse.x, mouse.y)) {
                currentTab = Tab.KEYBINDS;
                rebindingAction = null;
                return;
            }
            if (audioTabBounds.contains(mouse.x, mouse.y)) {
                currentTab = Tab.AUDIO;
                rebindingAction = null;
                return;
            }
            if (howToPlayTabBounds.contains(mouse.x, mouse.y)) {
                currentTab = Tab.HOW_TO_PLAY;
                rebindingAction = null;
                return;
            }
            if (backTabBounds.contains(mouse.x, mouse.y)) {
                game.setScreen(previousScreen);
                return;
            }

            if (currentTab == Tab.HOW_TO_PLAY) {
                if (page1Button.contains(mouse.x, mouse.y)) {
                    howToPlayPage = 1;
                }
                if (page2Button.contains(mouse.x, mouse.y)) {
                    howToPlayPage = 2;
                }
            }

            if (currentTab == Tab.KEYBINDS) {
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

            float bw = r.width * 0.4f;
            Rectangle box = new Rectangle(r.x+r.width-bw-20, r.y+10, bw, r.height-20);

            if (box.contains(mouse.x, mouse.y)) {
                rebindingAction = entry.actionId;
                break;
            }
        }
    }

    private void adjustAudioSliders(float mx, float my) {

        if (masterSliderBounds.contains(mx,my)) {
            float t = (mx - masterSliderBounds.x) / masterSliderBounds.width;
            SoundManager.setMasterVolume(MathUtils.clamp(t,0f,1f));
        }
        else if (musicSliderBounds.contains(mx,my)) {
            float t = (mx - musicSliderBounds.x) / musicSliderBounds.width;
            SoundManager.setMusicVolume(MathUtils.clamp(t,0f,1f));
        }
        else if (sfxSliderBounds.contains(mx,my)) {
            float t = (mx - sfxSliderBounds.x) / sfxSliderBounds.width;
            SoundManager.setSfxVolume(MathUtils.clamp(t,0f,1f));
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
