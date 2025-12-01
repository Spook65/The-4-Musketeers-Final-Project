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

public class SaveManager {

    private static final String SAVE_PATH = "savegame.json";

    private SaveManager() {}

    public static boolean hasSave() {
        FileHandle file = Gdx.files.local(SAVE_PATH);
        return file.exists();
    }

    public static void deleteSave() {
        FileHandle file = Gdx.files.local(SAVE_PATH);
        if (file.exists()) {
            file.delete();
            Gdx.app.log("SaveManager", "Save file deleted.");
        } else {
            Gdx.app.log("SaveManager", "No save file to delete.");
        }
    }

    public static void save(Player player) {
        if (player == null) return;

        SaveData data = new SaveData();

        Vector2 pos = player.getPosition();
        data.playerX = pos.x;
        data.playerY = pos.y;

        Inventory inv = player.getInventory();
        data.coins = inv.getCoins();

        for (Item item : inv.getItems()) {
            SaveItem si = new SaveItem();
            si.name = item.getName();
            si.price = item.getItemPrice();
            si.weight = item.getItemWeight();
            si.amount = item.getAmount();
            data.items.add(si);
        } 

        Json json = new Json();
        json.setUsePrototypes(false);
        json.setOutputType(JsonWriter.OutputType.json);

        FileHandle file = Gdx.files.local(SAVE_PATH);
        String text = json.prettyPrint(json.toJson(data));
        file.writeString(text, false);

        Gdx.app.log("SaveManager", "Game saved to: " + file.file().getAbsolutePath());
    }

    private static SaveData loadInternal() {
        FileHandle file = Gdx.files.local(SAVE_PATH);
        if (!file.exists()) return null;

        try {
            Json json = new Json();
            json.setUsePrototypes(false);
            json.setOutputType(JsonWriter.OutputType.json);
            String text = file.readString();
            return json.fromJson(SaveData.class, text);
        } catch (Exception e) {
            Gdx.app.error("SaveManager", "Failed to load save file", e);
            return null;
        }
    }

    public static void applyToPlayer(Player player) {
        SaveData data = loadInternal();
        if (data == null || player == null) {
            Gdx.app.log("SaveManager", "No save data found or player is null.");
            return;
        }

        // Position
        player.setPosition(new Vector2(data.playerX, data.playerY));

        // Inventory
        Inventory inv = player.getInventory();
        inv.clear();
        inv.setCoins(data.coins);

        for (SaveItem si : data.items) {
            Item item = new Item(si.name, si.price, si.weight, si.amount);
            inv.addItem(item);
        }

        Gdx.app.log("SaveManager", "Save data applied to player.");
    }

    public static class SaveData {
        public float playerX;
        public float playerY;
        public int coins;
        public Array<SaveItem> items = new Array<>();
    }

    public static class SaveItem {
        public String name;
        public float price;
        public float weight;
        public int amount;
    }
}
