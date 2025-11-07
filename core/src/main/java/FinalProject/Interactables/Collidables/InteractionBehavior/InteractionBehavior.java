package FinalProject.Interactables.Collidables.InteractionBehavior;

import FinalProject.Interactables.Collidables.Npc;
import FinalProject.Player.Player;

public interface InteractionBehavior {
    void  interact(Npc npc, Player player);
}
