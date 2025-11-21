package FinalProject.Interactables.Characters.InteractionBehavior;

import FinalProject.Interactables.Characters.Npc;
import FinalProject.Systems.DialogueSystem;
import FinalProject.Player.Player;

public class DialogueBehavior implements InteractionBehavior {
    private final String dialogue;

    public DialogueBehavior(String name){
        this.dialogue = "Hello my name is " + name + " lets go rob some houses.";
    }

    @Override
    public void interact(Npc npc, Player player) {
        DialogueSystem.start(dialogue);
    }
}
