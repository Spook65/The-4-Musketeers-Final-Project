package FinalProject.Managers;

import java.util.HashMap;
import com.badlogic.gdx.graphics.Texture;

public class TextureManager {
    // This is a unique class. Only one of this class will exist at all times and
    // can be accessed from anywhere in our project by calling TextureManager.
    // You can think of it as a global Class.
    private static final HashMap<String, Texture> textureMap = new HashMap<>();

    public static void init(){
        var assetManager = AssetLoader.getManager();

        textureMap.put("ui", assetManager.get("Textures/Inventory.png", Texture.class));
        textureMap.put("pizza", assetManager.get("Textures/Pizza.png", Texture.class));
        textureMap.put("Amanda", assetManager.get("Characters/Amanda.png", Texture.class));
        textureMap.put("Mr.Moncler", assetManager.get("Characters/Mr.Moncler.png", Texture.class));
        textureMap.put("character3", assetManager.get("Characters/character3.png", Texture.class));

        System.out.println("Successfully loaded textures in TextureManager");
    }

    public static Texture get(String key) {
        return textureMap.get(key);
    }
}
