package FinalProject.Managers;

import FinalProject.Player.Inventory;
import FinalProject.Player.PlayerStats;

public class InventoryManager {
    private static Inventory playerInventory = null;

    public static Inventory getPlayerInventory(PlayerStats stats) {
        if (playerInventory == null) {
            float baseWeight = 40;
            float maxWeight = baseWeight + stats.getStrength() * 10f;
            playerInventory = new Inventory(maxWeight);
        } else {
            float newMaxWeight = stats.getStrength() * 10f;
            playerInventory.updateMaxWeight(newMaxWeight);
        }
        return playerInventory;
    }

    public static void resetInventory(PlayerStats stats) {
        float maxWeight = stats.getStrength() * 10f;
        playerInventory = new Inventory(maxWeight);
    }

    public static void dispose() {
        playerInventory = null;
    }
}
