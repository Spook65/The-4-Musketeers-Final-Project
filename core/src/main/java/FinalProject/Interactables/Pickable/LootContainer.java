package FinalProject.Interactables.Pickable;

import FinalProject.Enums.ContainerType;
import FinalProject.Interactables.Interactable;
import FinalProject.Loot.Item;
import FinalProject.Loot.LootTable;
import FinalProject.Managers.LootTableManager;
import FinalProject.Managers.SoundManager;
import FinalProject.Player.Player;
import FinalProject.Systems.LootSearchSystem;
import FinalProject.UIUtilities;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class LootContainer implements Interactable, Pickable {
    private final Rectangle rectangle;
    private Array<Item> items;
    private LootTable lootTable;
    private ContainerType containerType;
    private int searchableSpace;
    private float lockLevel;
    private boolean isLocked;
    private boolean opened;

    public LootContainer(Rectangle bounds, String containerType){
        this.items = new Array<>();
        this.rectangle = bounds;
        this.isLocked = false;
        this.opened = false;

        switch (containerType){
            case "common":
                this.containerType = ContainerType.COMMON;
                this.lootTable = LootTableManager.get("commonLootTable");
                this.searchableSpace = 12;
                break;

            case "rare":
                this.containerType = ContainerType.RARE;
                break;

            case "legendary":
                this.containerType = ContainerType.LEGENDARY;
                break;

            default:
                break;
        }

        for (int i = 0; i < searchableSpace; i++){
            items.add(lootTable.rollItem());
        }
    }

    @Override
    public boolean canInteract(Player player) {
        // Expand player rectangle to account for knockback knocking player out of reach.
        Rectangle expanded = new Rectangle(player.getBounds());
        int expandAmount = 15;
        expanded.setSize(expanded.width + expandAmount, expanded.height + expandAmount); // Grow by 15 px each way
        expanded.setCenter(player.getBounds().x + player.getBounds().width / 2,
            player.getBounds().y + player.getBounds().height / 2);  // Account for rectangle growing not from the center.

        return expanded.overlaps(this.rectangle);
    }

    @Override
    public void interact(Player player){
        this.opened = true;
        LootSearchSystem.start(player, items);
        if (items.notEmpty()) {
            System.out.println("Chest opened! Dropping loot from: " + items.pop().getName());
        }
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (opened){
        }
    }

    @Override
    public float getLockLevel(){
        return lockLevel;
    }

    @Override
    public Rectangle getRectangle() {
        return rectangle;
    }

    public void unlock(){
        this.isLocked = false;
        SoundManager.play("lock_picked");
    }

    public Array<Item> getItems(){
        return items;
    }
}
