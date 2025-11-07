package FinalProject.Interactables.Characters.InteractionBehavior;

import FinalProject.Interactables.Characters.Npc;
import FinalProject.Player.Player;

public interface InteractionBehavior {
    void  interact(Npc npc, Player player);
}
