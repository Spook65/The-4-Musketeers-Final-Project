package FinalProject.Systems;

import FinalProject.Interactables.Pickable.LootContainer;
import FinalProject.Loot.Item;
import FinalProject.Player.Player;
import com.badlogic.gdx.utils.Array;

public class LootSearchSystem {
    private Player player;
    private LootContainer lootContainer;
    private float nextRevealTime;

    private static LootSearchSystem instance;

    public static void start(Player player, LootContainer lootContainer) {
        instance = new LootSearchSystem(player, lootContainer);
    }

    private LootSearchSystem(Player player, LootContainer lootContainer) {
        this.player = player;
        this.lootContainer = lootContainer;
    }
}
