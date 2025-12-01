package FinalProject.Player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.Array;
import FinalProject.Interactables.Interactable;
import FinalProject.Interactables.Characters.Npc;
import FinalProject.Systems.DialogueSystem;
import FinalProject.ShopSystem;

public class PlayerInteract {
    private final Array<Interactable> interactables;

    public PlayerInteract(Array<Interactable> interactables) {
        this.interactables = interactables;
    }

    public void update(Player player) {
        boolean ePressed = Gdx.input.isKeyJustPressed(Input.Keys.E);

        // If dialogue is open, let E close it
        if (DialogueSystem.isOpen() && ePressed) {
            DialogueSystem.close();
            return;
        }

        // Don't process interactions while dialogue is active
        if (DialogueSystem.isDialogueActive()) return;

        for (Interactable interactable : interactables) {
            if (!interactable.canInteract(player)) continue;

            if (ePressed) {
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
