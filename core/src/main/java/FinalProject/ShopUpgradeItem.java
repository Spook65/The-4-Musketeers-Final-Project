package FinalProject;

public class ShopUpgradeItem {

    public enum StatType {
        LEVEL,
        DEXTERITY,
        LUCK,
        CHARISMA
    }

    private final String name;
    private final StatType statType;
    private final float amount;
    private final int tier;
    private final int price;

    public ShopUpgradeItem(String name,
                           StatType statType,
                           float amount,
                           int tier,
                           int price) {
        this.name = name;
        this.statType = statType;
        this.amount = amount;
        this.tier = tier;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public StatType getStatType() {
        return statType;
    }

    public float getAmount() {
        return amount;
    }

    public int getTier() {
        return tier;
    }

    public int getPrice() {
        return price;
    }
}
