package FinalProject.Managers;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;


public class AssetLoader {
    private static AssetManager assetManager;

    public static void init() {
        assetManager = new AssetManager();
        assetManager.setLoader(TiledMap.class, new TmxMapLoader());
    }

    public static void queueAssets() {
        assetManager.load("Loading Screen BG.png", Texture.class);
        assetManager.load("Loading Bar.png", Texture.class);
        assetManager.load("Loading Fill.png", Texture.class);
        assetManager.load("Textures/Inventory.png", Texture.class);


        assetManager.load("Characters/character3.png", Texture.class);
        assetManager.load("Characters/Amanda.png", Texture.class);
        assetManager.load("Characters/Mr.Moncler.png", Texture.class);
        assetManager.load("Textures/pizza.png", Texture.class);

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

    public static void dispose() {
        assetManager.dispose();
    }
}
