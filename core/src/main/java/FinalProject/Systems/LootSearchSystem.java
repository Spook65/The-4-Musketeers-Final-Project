package FinalProject.Systems;

import FinalProject.Interactables.Pickable.LootContainer;
import FinalProject.Loot.Item;
import FinalProject.Player.Player;
import FinalProject.UIUtilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

public class LootSearchSystem {
    private Player player;
    private static LootContainer lootContainer;
    private static Array<Item> items;
    private static int revealed;
    private static float progress;
    private static float progressPercentage;
    private static float progressMultiplier;
    private float timer;
    private static boolean allItemsRevealed = false;

    private static LootSearchSystem instance;

    public static void start(Player player, LootContainer lootContainer) {
        instance = new LootSearchSystem(player, lootContainer);
        UIUtilities.setPlayerInventory(player.getInventory());

        if (player.getInventoryUI() != null && !player.getInventoryUI().isVisible()) {
            player.getInventoryUI().toggle();
        }

        UIUtilities.passContainer(lootContainer.getItems());
    }
    
    private LootSearchSystem(Player player, LootContainer lootContainer) {
        this.player = player;
        LootSearchSystem.lootContainer = lootContainer;
        LootSearchSystem.items = lootContainer.getItems();
        LootSearchSystem.progress = 0.0f;
        LootSearchSystem.progressPercentage = 0.0f;
        LootSearchSystem.progressMultiplier = player.getStats().getDexterity() / 10 + 1;
        LootSearchSystem.revealed = lootContainer.getRevealedSpace();
        LootSearchSystem.allItemsRevealed = false;
    }
    
    public static void onItemRemoved(int removedIndex) {
        if (instance == null) return;
        
        // If we removed an item that was already revealed, decrease the revealed count
        if (removedIndex < revealed) {
            revealed--;
            lootContainer.setRevealedSpace(revealed);
            
            // If we were in the middle of revealing the next item, reset progress
            if (revealed >= items.size) {
                allItemsRevealed = true;
                progress = 0;
                progressPercentage = 0;
            }
        }
    }

    public static void close(){
        instance = null;
    }

    public static boolean isActive() {
        return instance != null;
    }

    public static void draw(SpriteBatch spriteBatch) {
        if (instance == null) return;
        UIUtilities.drawLootSearchBox(spriteBatch, items, revealed, progressPercentage);
    }

    public static void update(float delta) {
        if (instance == null) return;

        UIUtilities.handleLootSelection();

        if (revealed >= items.size) {
            allItemsRevealed = true;
            return;
        }

        instance.timer += delta;
        // Example: every 1 second, increase progress a bit
        if (instance.timer >= 0.01f) {
            // Reset the timer
            instance.timer = 0f;

            progress += MathUtils.random(0.001f, 0.005f) * progressMultiplier;
            progressPercentage = MathUtils.clamp(progress / 1, 0f, 1f);

            if (progress >= 1f) {
                revealed++;
                lootContainer.setRevealedSpace(revealed);
                if (revealed <= items.size) {
                    System.out.println("LootSearchSystem revealed: " + items.get(revealed - 1).getName());
                }
                progress = 0;
                progressPercentage = 0;

                if (revealed >= items.size){
                    lootContainer.setSearched(true);
                    allItemsRevealed = true;
                }
            }
        }
    }

    public static boolean areAllItemsRevealed() {
        return allItemsRevealed;
    }

    public static void dispose(){
        instance = null;
        allItemsRevealed = false;
    }
}