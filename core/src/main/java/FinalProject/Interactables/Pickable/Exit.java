package FinalProject.Interactables.Pickable;

import FinalProject.Interactables.Interactable;
import FinalProject.Managers.SoundManager;
import FinalProject.Player.Player;
import FinalProject.Systems.LockPickSystem;
import FinalProject.UIUtilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Rectangle;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Exit implements Interactable, Pickable, ActionListener {
    private Rectangle rectangle;
    private boolean isLocked = false;
    private float lockLevel;

    public Exit(Rectangle rectangle){
        this.rectangle = rectangle;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // This method is called when the button is clicked

    }

    @Override
    public boolean canInteract(Player player) {
        Rectangle expanded = new Rectangle(player.getBounds());

        int expandAmount = 15;
        expanded.setSize(expanded.width + expandAmount, expanded.height + expandAmount); // Grow by 15 px each way
        expanded.setCenter(player.getBounds().x + player.getBounds().width / 2, player.getBounds().y + player.getBounds().height / 2);  // Account for rectangle growing not from the center.

        return expanded.overlaps(this.rectangle);
    }
    @Override
    public void interact(Player player) {
        if (isLocked) {
            SoundManager.play("locked_door");
            LockPickSystem.start(player, this);
        } else {
            SoundManager.get("unlocked_door").play(1, 2, 1);
            UIUtilities.changeSpriteBatch(null);
            player.getGameScreen().backToWorld();
            player.getGameScreen().cancelRobbery();
        }
    }
    @Override
    public void draw(SpriteBatch spriteBatch){

    }

    @Override
    public float getLockLevel(){
        return lockLevel;
    }

    @Override
    public Rectangle getRectangle() {
        return this.rectangle;
    }

    public void unlock(){
        this.isLocked = false;
        SoundManager.play("lock_picked");}
}
