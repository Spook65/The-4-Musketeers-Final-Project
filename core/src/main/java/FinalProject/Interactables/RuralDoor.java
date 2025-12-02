package FinalProject.Interactables;

import FinalProject.Managers.InventoryManager;
import FinalProject.Managers.SoundManager;
import FinalProject.Player.Inventory;
import FinalProject.Player.Player;
import FinalProject.Screens.GameScreen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class RuralDoor implements Interactable {
    private Rectangle rectangle;
    private GameScreen gameScreen;
    private boolean isLocked;
    private Inventory inventory;

    public RuralDoor(Rectangle rectangle){
        this.rectangle = rectangle;

        this.isLocked = false;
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
        } else {
            SoundManager.get("unlocked_door").play(1, 2, 1);
            if (this.gameScreen == null){
                int number = MathUtils.random(1, 4);
                this.gameScreen = new GameScreen(player.getGameScreen().getGame(),new TmxMapLoader().load("TiledMaps/rural.tmx"));
                player.getGameScreen().setGameScreen(this.gameScreen);
                this.inventory = InventoryManager.getPlayerInventory(player.getStats());
            } else {
                player.getGameScreen().setGameScreen(this.gameScreen);
            }
        }
    }
    @Override
    public void draw(SpriteBatch spriteBatch){

    }

    @Override
    public Rectangle getRectangle() {
        return this.rectangle;
    }

    public void unlock(){
        this.isLocked = false;
        SoundManager.get("unlocked_door").play(1, 5, 1);
    }
}
