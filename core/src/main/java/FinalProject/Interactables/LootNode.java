package FinalProject.Interactables;

import FinalProject.Enums.ContainerType;
import FinalProject.Loot.Item;
import FinalProject.Loot.LootTable;
import FinalProject.Managers.LootTableManager;
import FinalProject.Managers.TextureManager;
import FinalProject.Player.Player;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class LootNode implements Interactable {
    Rectangle rectangle;
    LootTable lootTable;
    ContainerType containerType;
    Item item;
    boolean taken;

    public LootNode(Rectangle bounds, String containerType){
        this.rectangle = bounds;
        this.rectangle.x = rectangle.x - 8;
        this.rectangle.y = rectangle.y - 8;
        this.taken = false;

        switch (containerType){
            case "common":
                this.containerType = ContainerType.COMMON;
                this.lootTable = LootTableManager.get("commonLootTable");
                item = lootTable.rollItem();
                break;

            case "rare":
                this.containerType = ContainerType.RARE;
                this.lootTable = LootTableManager.get("rareLootTable");
                if (this.lootTable != null) {
                    item = lootTable.rollItem();
                }
                break;

            case "legendary":
                this.containerType = ContainerType.LEGENDARY;
                this.lootTable = LootTableManager.get("legendaryLootTable");
                if (this.lootTable != null) {
                    item = lootTable.rollItem();
                }
                break;

            default:
                break;
        }
    }

    public LootNode(Rectangle bounds, Item item) {
        this.rectangle = bounds;
        this.item = item;
        this.taken = false;
        this.containerType = null;
        this.lootTable = null;
    }

    @Override
    public boolean canInteract(Player player) {
        // Expand player rectangle to account for knockback knocking player out of reach.
        Rectangle expanded = new Rectangle(player.getBounds());
        int expandAmount = 23;
        expanded.setSize(expanded.width + expandAmount, expanded.height + expandAmount); // Grow by expanded amount px each way
        expanded.setCenter(player.getCollisionRectangle().x + player.getCollisionRectangle().width / 2,
                            player.getCollisionRectangle().y + player.getCollisionRectangle().height / 2);  // Account for rectangle growing not from the center.

        return player.getCollisionRectangle().overlaps(this.rectangle) && !taken;
    }

    @Override
    public void interact(Player player){
        if (!taken && item != null){
            if (player.getInventory().addItem(item)) {
                this.taken = true;
                System.out.println("Picked up: " + item.getName() + " (Weight: " + item.getItemWeight() + "g)");
            } else {
                System.out.println("Cannot pick up " + item.getName() + " - inventory too heavy!");
            }
        }
    }

    @Override
    public void draw(SpriteBatch spritebatch){
        if (!this.taken && item != null){
            // Spawned Loot has not been taken.
            Vector2 spawnLocation = new Vector2();
            this.rectangle.getCenter(spawnLocation);
            spawnLocation = spawnLocation.add(new Vector2(-8, -5));

            spritebatch.draw(this.item.getTexture(), spawnLocation.x, spawnLocation.y, 30, 30);
        }
    }

    @Override
    public Rectangle getRectangle() {
        return rectangle;
    }
}
