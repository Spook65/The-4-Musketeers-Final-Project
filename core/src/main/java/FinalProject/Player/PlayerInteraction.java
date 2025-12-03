package FinalProject.Player;

import FinalProject.UIUtilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;
import FinalProject.Interactables.Interactable;
import FinalProject.Interactables.Characters.Npc;
import FinalProject.Systems.DialogueSystem;
import FinalProject.ShopSystem;

public class PlayerInteraction {
    private final Array<Interactable> interactables;
    private Player player;
    private boolean canInteract;

    public PlayerInteraction(Array<Interactable> interactables) {
        this.interactables = interactables;
    }

    public void update(Player player) {
        this.canInteract = false;

        if (this.player != player) {
            this.player = player;
        }

        for (Interactable interactable : interactables){
            if (interactable.canInteract(player)){
                this.canInteract = true;
            }
        }
    }

    public void draw(SpriteBatch spriteBatch) {
        if (canInteract){
            UIUtilities.drawInteractUI(spriteBatch, this.player);
        }
    }

    public void interact(Player player) {
        // If dialogue is open, let E close it
        if (DialogueSystem.isOpen()) {
            DialogueSystem.close();
            return;
        }

        // Don't process interactions while dialogue is active
        if (DialogueSystem.isDialogueActive() || ShopSystem.isOpen()) return;

        for (Interactable interactable : interactables) {
            if (!interactable.canInteract(player)) continue;

            if (true) {
                try {
                    if (interactable instanceof Npc npc) {
                        String dialogue = npc.getDialogue();
                        if (!dialogue.isEmpty()) {
                            // Set what happens after dialogue closes
                            if (npc.hasShop()) {
                                DialogueSystem.setOnClose(() -> {
                                    ShopSystem.open(npc, player);
                                });
                            }
                            DialogueSystem.start(dialogue);
                        }
                    } else {
                        interactable.interact(player);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                break;
            }
        }
    }
}
