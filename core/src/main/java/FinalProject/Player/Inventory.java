package FinalProject.Player;

import FinalProject.Loot.Item;
import com.badlogic.gdx.utils.Array;

public class Inventory {
    private final Array<Item> items;
    private final float maxWeight;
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

    public void clear() {
        items.clear();
        currentWeight = 0f;
        coins = 0;
    }
}
