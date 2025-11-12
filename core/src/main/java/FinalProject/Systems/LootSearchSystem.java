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

    private static LootSearchSystem instance;

    public static void start(Player player, LootContainer lootContainer) {
        instance = new LootSearchSystem(player, lootContainer);
    }

    private LootSearchSystem(Player player, LootContainer lootContainer) {
        this.player = player;
        this.lootContainer = lootContainer;
        this.items = lootContainer.getItems();
        this.progress = 0.0f;
        this.progressPercentage = 0.0f;
        this.progressMultiplier = player.getStats().getDexterity() / 10 + 1;
        this.revealed = lootContainer.getRevealedSpace();
    }

    public static void close(){
        instance = null;
    }

    public static void draw(SpriteBatch spriteBatch) {
        if (instance == null) return;
        UIUtilities.drawLootSearchBox(items, revealed, progressPercentage);
    }

    public static void update(float delta) {
        if (instance == null || revealed >= items.size) return;

        instance.timer += delta;
        // Example: every 1 second, increase progress a bit
        if (instance.timer >= 0.01f) {
            // Reset the timer
            instance.timer = 0f;

                instance.progress += MathUtils.random(0.001f, 0.005f) * instance.progressMultiplier;
                instance.progressPercentage = MathUtils.clamp(instance.progress / 1, 0f, 1f);

                if (instance.progress >= 1f) {
                    revealed++;
                    lootContainer.setRevealedSpace(revealed);
                    System.out.println("LootSearchSystem revealed: " + items.get(revealed - 1).getName());
                    instance.progress = 0;
                    instance.progressPercentage = 0;

                    if (revealed > items.size){
                        instance.lootContainer.setSearched(true);
                    }
                }
        }
    }

    public static void dispose(){
        instance = null;
    }
}
