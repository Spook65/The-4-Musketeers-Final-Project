package FinalProject.Managers;

import java.util.HashMap;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class TextureManager {
    // This is a unique class. Only one of this class will exist at all times and
    // can be accessed from anywhere in our project by calling TextureManager.
    // You can think of it as a global Class.
    private static final HashMap<String, Texture> textureMap = new HashMap<>();

    private TextureManager() {
    }

    public static void init(){
        loadManifest("manifests/textures.json");
        System.out.println("Successfully loaded textures in TextureManager");
    }

    private static void loadManifest(String manifestPath) {
        AssetManager assetManager = AssetLoader.getManager();
        FileHandle file = Gdx.files.internal(manifestPath);

        if (!file.exists()) {
            throw new IllegalStateException("Manifest not found: " + manifestPath);
        }

        JsonReader jsonReader = new JsonReader();
        JsonValue manifest = jsonReader.parse(file);

        loadTextureEntries(assetManager, manifest.get("textures"));
        loadButtonEntries(assetManager, manifest.get("buttons"));
    }

    private static void loadTextureEntries(AssetManager assetManager, JsonValue textures) {
        if (textures == null) return;

        for (JsonValue entry : textures) {
            String key = entry.name();
            String path = entry.asString();

            if (!assetManager.isLoaded(path, Texture.class)) {
                System.out.println("Texture not loaded yet: " + path);
                continue;
            }

            Texture texture = assetManager.get(path, Texture.class);
            textureMap.put(key, texture);
        }
    }

    private static void loadButtonEntries(AssetManager assetManager, JsonValue buttons) {
        if (buttons == null) return;

        String pattern = buttons.getString("pattern", null);
        int from = buttons.getInt("from", 0);
        int to = buttons.getInt("to", -1);

        if (pattern == null || to < from) {
            System.out.println("Invalid pattern in Texture Manager: " + pattern);
            return;
        }

        for (int i = from; i <= to; i++) {
            String key = "UI-" + i;
            String path = String.format(pattern, i);

            if (!assetManager.isLoaded(path, Texture.class)) {
                System.out.println("Texture not loaded yet: " + path);
                continue;
            }

            Texture texture = assetManager.get(path, Texture.class);
            textureMap.put(key, texture);
        }
    }

    public static Texture get(String key) {
        if (!textureMap.containsKey(key)){
            System.out.println("Texture not found: " + key);
        }
        return textureMap.get(key);
    }
}
