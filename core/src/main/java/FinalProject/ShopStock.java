package FinalProject;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

public class ShopStock {

    private final Array<ShopItem> items = new Array<>();
    private final Array<ShopUpgradeItem> upgrades = new Array<>();

    public ShopStock() {
        generateRings();
        generateUpgrades();
    }


    private void generateRings() {
        addRing("Diamond Gold Ring");
        addRing("Gold Ring");
        addRing("Diamond Silver Ring");
        addRing("Sapphire Gold Ring");
        addRing("Emerald Gold Ring");
        addRing("Ruby Gold Ring");
    }

    private void addRing(String name) {
        int weight = MathUtils.random(1, 10);
        int price = weight * 10;
        items.add(new ShopItem(name, weight, price));
    }


    private void generateUpgrades() {
        addUpgrade("Level Boost I",
            ShopUpgradeItem.StatType.LEVEL,
            1f, 1);
        addUpgrade("Dexterity Boost I",
            ShopUpgradeItem.StatType.DEXTERITY,
            0.5f, 1);
        addUpgrade("Luck Boost I",
            ShopUpgradeItem.StatType.LUCK,
            0.5f, 1);
        addUpgrade("Charisma Boost I",
            ShopUpgradeItem.StatType.CHARISMA,
            0.5f, 1);

        addUpgrade("Level Boost II",
            ShopUpgradeItem.StatType.LEVEL,
            1f, 2);
        addUpgrade("Dexterity Boost II",
            ShopUpgradeItem.StatType.DEXTERITY,
            1.0f, 2);
        addUpgrade("Luck Boost II",
            ShopUpgradeItem.StatType.LUCK,
            1.0f, 2);
        addUpgrade("Charisma Boost II",
            ShopUpgradeItem.StatType.CHARISMA,
            1.0f, 2);
    }

    private void addUpgrade(String name,
                            ShopUpgradeItem.StatType type,
                            float amount,
                            int tier) {

        int weight = MathUtils.random(1, 10);
        int price = weight * 10 * tier;

        upgrades.add(new ShopUpgradeItem(name, type, amount, tier, price));
    }

    public Array<ShopItem> getItems() {
        return items;
    }

    public Array<ShopUpgradeItem> getUpgrades() {
        return upgrades;
    }
}
