package FinalProject.Interactables.Characters.InteractionBehavior;

import FinalProject.Interactables.Characters.Npc;
import FinalProject.Player.Player;
import FinalProject.ShopSystem;
import FinalProject.Systems.DialogueSystem;

public class DialogueThenShopBehavior implements InteractionBehavior {

    @Override
    public void interact(Npc npc, Player player) {
        // Step 1: Start dialogue if it's not already active
        if (!DialogueSystem.isDialogueActive()) {
            DialogueSystem.start(npc.getDialogue());

            // When dialogue closes, open the shop automatically
            DialogueSystem.setOnClose(() -> {
                if (npc.hasShop()) {
                    ShopSystem.open(npc, player);
                }
            });
        }
    }
}
