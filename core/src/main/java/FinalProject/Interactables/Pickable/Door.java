package FinalProject.Interactables.Pickable;

import FinalProject.Interactables.Interactable;
import FinalProject.Screens.GameScreen;
import FinalProject.Systems.LockPickSystem;
import FinalProject.Managers.SoundManager;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import FinalProject.Player.Player;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Door implements Interactable, Pickable, ActionListener {
    private Rectangle rectangle;
    private GameScreen gameScreen;
    private boolean isLocked;
    private float lockLevel;

    public Door(Rectangle rectangle){
        this.rectangle = rectangle;
        this.lockLevel = 3f;

        if (Math.random() > 0.25){
            this.isLocked = false;
        } else {
            this.isLocked = true;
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
        if (isLocked) {
            SoundManager.play("locked_door");
            LockPickSystem.start(player, this);
        } else {
            SoundManager.play("unlocked_door");
            if (this.gameScreen == null){
                int number = MathUtils.random(3);
                GameScreen newScreen = new GameScreen(player.getGameScreen().getGame(),new TmxMapLoader().load("TiledMaps/common_room_" + number + ".tmx"));
                this.gameScreen = newScreen;
                player.getGameScreen().setGameScreen(this.gameScreen);
            } else {
                player.getGameScreen().setGameScreen(this.gameScreen);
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
