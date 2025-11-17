package FinalProject.Managers;

import FinalProject.Loot.LootItem;
import FinalProject.Loot.LootTable;
import FinalProject.Enums.MaterialType;

import java.util.HashMap;
import java.util.Map;

public class LootTableManager {
    private static final Map<String, LootTable> tables = new HashMap<>();

    public static void init() {
        // Common loot table
        LootTable commonLootTable = new LootTable();
        commonLootTable.addItem(
            new LootItem(
            "Diamond Gold Ring",
            MaterialType.GOLD,
            35,
            1.8f, 9.6f,
            1, 1,
            450, 1200));
        commonLootTable.addItem(
            new LootItem(
                "Emerald Gold Ring",
                MaterialType.GOLD,
                25,
                1.8f, 9.6f,
                1, 1,
                600, 1500));
        commonLootTable.addItem(
            new LootItem(
                "Saphire Gold Ring",
                MaterialType.GOLD,
                15,
                1.8f, 9.6f,
                1, 1,
                500, 1000));
        commonLootTable.addItem(
            new LootItem(
                "Ruby Gold Ring",
                MaterialType.GOLD,
                5,
                1.8f, 9.6f,
                1, 1,
                580, 1800));
        commonLootTable.addItem(
            new LootItem(
                "Gold Ring",
                MaterialType.GOLD,
                45,
                1.4f, 9.2f,
                1, 1,
                0, 0));

        tables.put("commonLootTable", commonLootTable);

        LootTable rareLootTable = new LootTable();
        // TODO: ADD ITEMS HERE
        tables.put("rareLootTable", commonLootTable);

        LootTable legendaryLootTable = new LootTable();
        // TODO: ADD ITEMS HERE
        tables.put("legendaryLootTable", commonLootTable);


        System.out.println("Successfully loaded loot tables in LootTableManager!");
    }

    public static LootTable get(String id) {
        return tables.get(id);
    }
}
