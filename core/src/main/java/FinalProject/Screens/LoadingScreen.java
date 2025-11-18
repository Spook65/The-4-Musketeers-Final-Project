package FinalProject.Screens;

import FinalProject.Main;
import FinalProject.Managers.*;
import FinalProject.FootstepSFX;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;

public class LoadingScreen implements Screen {

    private final Main game;

    private OrthographicCamera camera;
    private SpriteBatch batch;
    private BitmapFont font;

    private Texture bgTexture;
    private Texture barFrameTexture;
    private Texture barFillTexture;

    private boolean initializedAssets = false;
    private boolean finishedLoading = false;

    public LoadingScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {

        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.4F);

        AssetLoader.init();
        AssetLoader.loadLoadingScreenAssets();

        bgTexture = AssetLoader.get("UI-72.png", Texture.class);
        barFrameTexture = AssetLoader.get("Loading Bar.png", Texture.class);
        barFillTexture = AssetLoader.get("Loading Fill.png", Texture.class);

        AssetLoader.queueAssets();
        System.out.println("Queued all assets for loading...");
    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        float progress = AssetLoader.getProgress();

        if (!finishedLoading) {
            finishedLoading = AssetLoader.getManager().update(10);
        }

        batch.begin();

        batch.draw(bgTexture,
            0, 0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight());

        float barWidth = Gdx.graphics.getWidth() * 0.5f;
        float barHeight = 80f;
        float x = (Gdx.graphics.getWidth() - barWidth) / 2f;
        float y = (Gdx.graphics.getHeight() - barHeight) / 2f;

        // 🔥 FIXED: Frame now matches bar size
        batch.draw(barFrameTexture, x, y, barWidth, barHeight);

        // Fill remains the same (was already correct)
        batch.draw(barFillTexture, x, y, barWidth * progress, barHeight);

        String text = "Loading... " + (int) (progress * 100) + "%";
        GlyphLayout layout = new GlyphLayout(font, text);

        font.draw(batch, text,
            x + barWidth / 2f - layout.width / 2f,
            y + barHeight + 100f);

        batch.end();

        if (finishedLoading && !initializedAssets) {
            initializedAssets = true;
            initializeManagers();
            game.showMainScreen();
        }
    }

    private void initializeManagers() {

        TextureManager.init();
        AnimationManager.init();
        LootTableManager.init();
        SoundManager.init();
        FootstepSFX.init();
    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        bgTexture.dispose();
        barFrameTexture.dispose();
        barFillTexture.dispose();
    }
}
