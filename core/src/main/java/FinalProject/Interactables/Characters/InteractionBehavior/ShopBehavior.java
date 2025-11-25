package FinalProject.Interactables.Characters.InteractionBehavior;

import FinalProject.Interactables.Characters.Npc;
import FinalProject.Player.Player;
import FinalProject.ShopSystem;

public class ShopBehavior implements InteractionBehavior {

    @Override
    public void interact(Npc npc, Player player) {
        ShopSystem.open(npc, player);
    }
}
