package FinalProject.Player;

import FinalProject.Loot.Item;
import com.badlogic.gdx.utils.Array;

public class Inventory {
    private final Array<Item> items;
    private float maxWeight;
    private float currentWeight;
    private int coins;

    public Inventory(float maxWeight) {
        this.maxWeight = maxWeight;
        this.items = new Array<>();
        this.coins = 0;
        this.currentWeight = 0f;
    }

    public boolean addItem(Item item) {
        float totalWeight = item.getItemWeight() * item.getAmount();

        if (currentWeight + totalWeight <= maxWeight) {
            items.add(item);
            currentWeight += totalWeight;
            System.out.println("Added " + item.getName() + " to inventory. Weight: " + totalWeight);
            return true;
        }

        System.out.println("Inventory too heavy! Need " + totalWeight + " weight, only have " +
            (maxWeight - currentWeight) + " available.");
        return false;
    }

    public boolean canAddItem(Item item) {
        float totalWeight = item.getItemWeight() * item.getAmount();
        return currentWeight + totalWeight <= maxWeight;
    }

    public void removeItem(Item item) {
        if (items.removeValue(item, true)) {
            currentWeight -= item.getItemWeight() * item.getAmount();
        }
    }

    public void removeItem(int index) {
        if (index >= 0 && index < items.size) {
            Item removed = items.removeIndex(index);
            currentWeight -= removed.getItemWeight() * removed.getAmount();
            System.out.println("Removed " + removed.getName() + " from inventory");
        }
    }

    public void addCoins(int amount) {
        this.coins += amount;
    }

    public boolean removeCoins(int amount) {
        if (coins >= amount) {
            coins -= amount;
            return true;
        }
        return false;
    }

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
    }

    public Array<Item> getItems() {
        return items;
    }

    public int getSize() {
        return items.size;
    }

    public float getMaxWeight() {
        return maxWeight;
    }

    public float getCurrentWeight() {
        return currentWeight;
    }

    public float getAvailableWeight() {
        return maxWeight - currentWeight;
    }

    public void updateMaxWeight(float newMaxWeight) {
        this.maxWeight = newMaxWeight;
        System.out.println("Inventory max weight updated to: " + newMaxWeight);
    }

    public void applyStrengthStat(float strength) {
        float newMax = 50f + ((strength - 1f) * 15f);
        updateMaxWeight(newMax);
    }

    public void clear() {
        items.clear();
        currentWeight = 0f;
        coins = 0;
    }
}
