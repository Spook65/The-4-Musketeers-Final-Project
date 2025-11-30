package FinalProject.Interactables.Characters.InteractionBehavior;

import FinalProject.Interactables.Characters.Npc;
import FinalProject.Player.Player;
import FinalProject.ShopSystem;
import FinalProject.Systems.DialogueSystem;

public class DialogueThenShopBehavior implements InteractionBehavior {

    @Override
    public void interact(Npc npc, Player player) {
        // Step 1: Start dialogue if it's not already active
        if (!DialogueSystem.isOpen()) {
            DialogueSystem.start(npc.getDialogue());
            return;
        }

        // Step 2: If dialogue finished and player presses E, open shop
        if (!DialogueSystem.isOpen() && npc.hasShop() && player.isEPressed()) {
            ShopSystem.open(npc, player);
        }
    }
}
