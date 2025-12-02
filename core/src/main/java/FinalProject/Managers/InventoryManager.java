package FinalProject.Managers;

import FinalProject.Player.Inventory;
import FinalProject.Player.PlayerStats;

public class InventoryManager {
    private static Inventory playerInventory = null;

    public static Inventory getPlayerInventory(PlayerStats stats) {
        if (playerInventory == null) {
            playerInventory = new Inventory(calculateInventoryWeight(stats));
        } else {
            playerInventory.updateMaxWeight(calculateInventoryWeight(stats));
        }
        return playerInventory;
    }

    public static float calculateInventoryWeight (PlayerStats stats) {
        float baseWeight = 50;

        return baseWeight + stats.getStrength() * 10f;
    }

    public static void resetInventory(PlayerStats stats) {
        playerInventory = new Inventory(calculateInventoryWeight(stats));
    }

    public static void dispose() {
        playerInventory = null;
    }
}
