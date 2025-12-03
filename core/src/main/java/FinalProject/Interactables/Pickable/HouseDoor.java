package FinalProject.Interactables.Pickable;

import FinalProject.Interactables.Interactable;
import FinalProject.Screens.GameScreen;
import FinalProject.Systems.LockPickSystem;
import FinalProject.Managers.SoundManager;
import FinalProject.UIUtilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import FinalProject.Player.Player;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class HouseDoor implements Interactable, Pickable, ActionListener {
    private Rectangle rectangle;
    private GameScreen gameScreen;
    private boolean isLocked;
    private float lockLevel;

    public HouseDoor(Rectangle rectangle){
        this.rectangle = rectangle;
        this.lockLevel = 3f;

        if (Math.random() > 0.75){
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
            SoundManager.get("unlocked_door").play(1, 2, 1);
            if (this.gameScreen == null){
                String mapName = player.getGameScreen().getMap().getProperties().get("name", String.class);

                String roomName = null;
                if  (mapName.equals("rural")){
                    int number = Math.min(UIUtilities.grabANumber("rural"), 4);
                    roomName = "TiledMaps/common_room_" + number + ".tmx";
                } else if (mapName.equals("japantown")){
                    int number = Math.min(UIUtilities.grabANumber("japantown"), 4);
                    roomName = "TiledMaps/japan_room_" + number + ".tmx";
                }

                this.gameScreen = new GameScreen(player.getGameScreen().getGame(),new TmxMapLoader().load(roomName));
                player.getGameScreen().setGameScreen(this.gameScreen);
            } else {
                player.getGameScreen().setGameScreen(this.gameScreen);
            }

            //Screen changed.
            this.gameScreen.startRobberyTimer(calculateRobberyTimer(player));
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
        SoundManager.get("unlocked_door").play(1, 5, 1);
    }

    public float calculateRobberyTimer(Player player){
        float baseDuration = 25f; // In seconds.
        float durationIncrement = 10f;
        float duration = baseDuration  + (player.getStats().getLuck() * durationIncrement);

        return duration;
    }
}
