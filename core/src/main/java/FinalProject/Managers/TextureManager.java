package FinalProject.Managers;

import java.util.HashMap;
import java.util.logging.FileHandler;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

public class TextureManager {
    // This is a unique class. Only one of this class will exist at all times and
    // can be accessed from anywhere in our project by calling TextureManager.
    // You can think of it as a global Class.
	private static final HashMap<String, Texture> textureMap = new HashMap<>();

    public static void init(){
        // If you need to load a texture, please use the json.
        loadFromJson("manifests/textures.json");

        load("ui", "Textures/Inventory.png");

        int totalUIButtons = 763;
        for (int i = 1; i <= totalUIButtons; i++) {
            String UIName = "UI-" + i;
            load(UIName, "Textures/User_Interface/Buttons/" + UIName + ".png");
        }

        System.out.println("Successfully loaded textures in TextureManager");
    }

    private static void loadFromJson(String manifestPath) {
        FileHandle fh = Gdx.files.internal(manifestPath);
        if (!fh.exists()) {
            throw new IllegalStateException("Manifest not found: " + manifestPath);
        }

        JsonReader reader = new JsonReader();
        JsonValue root = reader.parse(fh);

        if (root.has("textures")) {
            JsonValue textures = root.get("textures");
            for (JsonValue entry : textures) {
                String key = entry.name();
                String path = entry.asString();
                load(key, path);
            }
        }

        if (root.has("buttons")) {
            JsonValue btn = root.get("buttons");
            String pattern = btn.getString("pattern");  // e.g. "Textures/User_Interface/Buttons/UI-%d.png"
            int from = btn.getInt("from");
            int to = btn.getInt("to");
            for (int i = from; i <= to; i++) {
                String key = "UI-" + i;
                String path = String.format(pattern, i);
                load(key, path);
            }
        }
    }

    private static boolean isImageFile(FileHandle file) {
        String ext = file.extension().toLowerCase();
        return ext.equals("png") || ext.equals("jpg") || ext.equals("jpeg");
    }

	public static void load(String key, String texturePath) {

        textureMap.put(key, new Texture(texturePath));
	}


//	public void dispose() {
//		for (Map.Entry<String, Texture> entry : textureMap.entrySet()) {
//			entry.getValue().dispose();
//		}
//		textureMap.clear();
//	}

    public static Texture get(String key) {

        return textureMap.get(key);
    }
}
