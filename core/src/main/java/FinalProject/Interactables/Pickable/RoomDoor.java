package FinalProject.Interactables.Pickable;

import FinalProject.Interactables.Interactable;
import FinalProject.Managers.SoundManager;
import FinalProject.Player.Player;
import FinalProject.Screens.GameScreen;
import FinalProject.Systems.LockPickSystem;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RoomDoor implements Interactable, Pickable, ActionListener {
    private Rectangle rectangle;
    private boolean isLocked;
    private float lockLevel;

    public RoomDoor(Rectangle rectangle){
        this.rectangle = rectangle;
        this.lockLevel = 3f;

        if (Math.random() > 0.25){
            this.isLocked = false;
        } else {
            this.isLocked = false;
        }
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
        Vector2 doorPos = new Vector2();
        this.rectangle.getPosition(doorPos);

        if (isLocked) {
            SoundManager.play("locked_door");
            LockPickSystem.start(player, this);
        } else {
            SoundManager.get("unlocked_door").play(1, 5, 1);
            if (player.getPosition().y > doorPos.y) {
                player.setPosition(doorPos.sub(new Vector2(0, 25)));
            } else if (player.getPosition().y < doorPos.y) {
                player.setPosition(doorPos.add(new Vector2(0, 5 + this.rectangle.getHeight())));
            }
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
