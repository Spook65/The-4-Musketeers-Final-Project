package FinalProject.Managers;

import FinalProject.Loot.Item;
import FinalProject.Player.Inventory;
import FinalProject.Player.Player;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.maps.tiled.TiledMap;

public class SaveManager {

    private static final String SAVE_PATH = "savegame.json";

    private SaveManager() {}

    public static boolean hasSave() {
        return Gdx.files.local(SAVE_PATH).exists();
    }

    public static void deleteSave() {
        FileHandle f = Gdx.files.local(SAVE_PATH);
        if (f.exists()) f.delete();
    }

    public static void save(Player player) {
        if (player == null) return;

        SaveData data = new SaveData();

        Vector2 pos = player.getPosition();
        data.playerX = pos.x;
        data.playerY = pos.y;

        // Save inventory
        Inventory inv = player.getInventory();
        data.coins = inv.getCoins();

        for (Item item : inv.getItems()) {
            SaveItem si = new SaveItem();
            si.name   = item.getName();
            si.price  = item.getItemPrice();
            si.weight = item.getItemWeight();
            si.amount = item.getAmount();
            data.items.add(si);
        }

        try {
            if (player.getGameScreen() != null) {
                TiledMap map = player.getGameScreen().getMap();
                if (map != null) {
                    data.mapName = map.getProperties().get("name", String.class);
                }
            }
        } catch (Exception ignored) {}

        Json json = new Json();
        json.setUsePrototypes(false);
        json.setOutputType(JsonWriter.OutputType.json);

        Gdx.files.local(SAVE_PATH).writeString(json.prettyPrint(json.toJson(data)), false);
    }

    private static SaveData loadInternal() {
        FileHandle f = Gdx.files.local(SAVE_PATH);
        if (!f.exists()) return null;

        try {
            Json json = new Json();
            json.setUsePrototypes(false);
            String txt = f.readString();
            return json.fromJson(SaveData.class, txt);
        } catch (Exception e) {
            return null;
        }
    }


    public static void applyToPlayer(Player player) {
        SaveData data = loadInternal();
        if (data == null) return;

        String mapName = data.mapName;
        if (mapName == null) {
            mapName = "";
        } else if (mapName.endsWith(".tmx")) {
            mapName = mapName.substring(0, mapName.length() - 4);
        }

        Inventory inv = player.getInventory();
        inv.clear();
        inv.setCoins(data.coins);

        for (SaveItem si : data.items) {
            inv.addItem(new Item(si.name, si.price, si.weight, si.amount));
        }


        if (mapName.equals("rural") || mapName.equals("japantown")) {
            player.setPosition(new Vector2(data.playerX, data.playerY));
        }
    }


    public static String getSavedMapName() {
        SaveData data = loadInternal();
        return (data != null ? data.mapName : null);
    }


    public static String getSavedWorldNameOrDefault() {
        SaveData data = loadInternal();
        if (data == null || data.mapName == null) return "rural";

        String map = data.mapName;

        if (map.endsWith(".tmx")) {
            map = map.substring(0, map.length() - 4);
        }

        if (map.equals("rural"))      return "rural";
        if (map.equals("japantown"))  return "japantown";

        if (map.startsWith("common_room")) return "rural";

        if (map.startsWith("japan_room"))  return "japantown";

        return "rural";
    }

    public static class SaveData {
        public float playerX;
        public float playerY;
        public int coins;
        public Array<SaveItem> items = new Array<>();
        public String mapName;
    }

    public static class SaveItem {
        public String name;
        public float price;
        public float weight;
        public int amount;
    }
}
