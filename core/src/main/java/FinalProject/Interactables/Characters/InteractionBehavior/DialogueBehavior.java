package FinalProject.Interactables.Characters.InteractionBehavior;

import FinalProject.Interactables.Characters.Npc;
import FinalProject.Systems.DialogueSystem;
import FinalProject.Player.Player;

public class DialogueBehavior implements InteractionBehavior {
    private final String dialogue;

    public DialogueBehavior(String dialogue){
        this.dialogue = dialogue;
    }

    @Override
    public void interact(Npc npc, Player player) {
        DialogueSystem.start(dialogue);
    }
}
