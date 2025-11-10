package FinalProject.Managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class AssetLoader {
    private static AssetManager assetManager;

    public static void init() {
        assetManager = new AssetManager();
        assetManager.setLoader(TiledMap.class, new TmxMapLoader());
    }

    public static void loadLoadingScreenAssets() {
        assetManager.load("Loading Screen BG.png", Texture.class);
        assetManager.load("Loading Bar.png", Texture.class);
        assetManager.load("Loading Fill.png", Texture.class);
        assetManager.load("UI-72.png", Texture.class);
        assetManager.finishLoading();
    }


        public static void queueAssets() {
            // Load all textures from textures.json dynamically
            JsonReader reader = new JsonReader();
            JsonValue root = reader.parse(Gdx.files.internal("manifests/textures.json"));

            if (root.has("textures")) {
                JsonValue textures = root.get("textures");
                for (JsonValue entry : textures) {
                    assetManager.load(entry.asString(), Texture.class);
                }
            }

            if (root.has("buttons")) {
                JsonValue btn = root.get("buttons");
                String pattern = btn.getString("pattern");
                int from = btn.getInt("from");
                int to = btn.getInt("to");
                for (int i = from; i <= to; i++) {
                    String path = String.format(pattern, i);
                    assetManager.load(path, Texture.class);
                }
            }

            assetManager.load("Textures/Inventory.png", Texture.class);

            assetManager.load("Characters/character3.png", Texture.class);
            assetManager.load("Characters/Amanda.png", Texture.class);
            assetManager.load("Characters/Mr.Moncler.png", Texture.class);
            assetManager.load("Textures/pizza.png", Texture.class);

            for (int i = 1; i <= 21; i++) {
                String soundName = (i >= 10)
                    ? "Sounds/Footsteps/Dirt/Steps_dirt-0" + i + ".ogg"
                    : "Sounds/Footsteps/Dirt/Steps_dirt-00" + i + ".ogg";
                assetManager.load(soundName, Sound.class);
            }

            assetManager.load("Sounds/main_menu_soundtrack.mp3", Music.class);
            assetManager.load("Sounds/adventure_soundtrack.mp3", Music.class);
            assetManager.load("Sounds/damn_son.mp3", Sound.class);
            assetManager.load("Sounds/locked_door.mp3", Sound.class);
            assetManager.load("Sounds/unlocked_door.mp3", Sound.class);
            assetManager.load("Sounds/lock_picking.mp3", Sound.class);
            assetManager.load("Sounds/lock_picked.mp3", Sound.class);

            assetManager.load("TiledMaps/rural.tmx", TiledMap.class);
        }

    public static boolean update() {
        return assetManager.update();
    }

    public static float getProgress() {
        return assetManager.getProgress();
    }

    public static <T> T get(String path, Class<T> type) {
        return assetManager.get(path, type);
    }

    public static AssetManager getManager() {
        return assetManager;
    }

    public static void dispose() {
        assetManager.dispose();
    }
}
