package FinalProject.Interactables.Characters;

import FinalProject.Interactables.Interactable;
import FinalProject.Interactables.Characters.InteractionBehavior.InteractionBehavior;
import FinalProject.Managers.AnimationManager;
import FinalProject.Player.Player;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Npc implements Interactable, Character {
    private String name;
    private String dialogue;
    private final Rectangle collisionRectangle;
    private final InteractionBehavior behavior;
    private final boolean hasShop;

    private final Animation<TextureRegion> currentAnimation;
    private final Animation<TextureRegion> idleAnimationUp;
    private final Animation<TextureRegion> idleAnimationRight;
    private final Animation<TextureRegion> idleAnimationLeft;
    private final Animation<TextureRegion> idleAnimationDown;
    private float animationTimer = 0f;

    private Vector2 position = new Vector2();

    public Npc(String name, InteractionBehavior behavior, boolean hasShop) {
        this.name = name;
        this.behavior = behavior;
        this.dialogue = "";
        this.hasShop = hasShop;
        int padding = 2;
        int npcWidth = 39;
        int npcHeight = 66;
        this.collisionRectangle = new Rectangle(position.x + padding, position.y, npcWidth, npcHeight);

        idleAnimationUp =  AnimationManager.get(name + ".standing.up");
        idleAnimationRight =  AnimationManager.get(name + ".standing.right");
        idleAnimationLeft =  AnimationManager.get(name + ".standing.left");
        idleAnimationDown =  AnimationManager.get(name + ".standing.down");

        currentAnimation = idleAnimationDown;
    }

    @Override
    public boolean canInteract(Player player) {
        // Grow player's collision rectangle.
        float offset = 18;
        Rectangle expandedRectangle = new Rectangle(player.getPosition().x + offset, player.getPosition().y + offset, 47, 84);
        expandedRectangle.setCenter(player.getBounds().x + player.getBounds().width / 2,
            player.getBounds().y + player.getBounds().height / 2);  // Account for rectangle growing not from the center.

        return expandedRectangle.overlaps(collisionRectangle);
    }

    @Override
    public void interact(Player player) {
        behavior.interact(this, player);
        //SoundManager.play("npc_greet");
    }

    @Override
    public void draw(SpriteBatch spriteBatch) {
        TextureRegion frame = currentAnimation.getKeyFrame(animationTimer, true);
        spriteBatch.draw(frame, position.x, position.y);
    }

    @Override
    public Rectangle getRectangle() {
        return null;
    }

    public void update(float delta) {
        this.animationTimer += delta;
        this.collisionRectangle.setPosition(position.x, position.y);
    }

    public void setPosition(Vector2 position){
        this.position = position;
    }

    public String getName(){
        return this.name;
    }

    public void setDialogue(String dialogue) {
        this.dialogue = dialogue;
    }

    public String getDialogue() {
        return this.dialogue;
    }

    public boolean hasShop() {
        return hasShop;
    }

    public InteractionBehavior getBehavior() {
        return behavior;
    }

    @Override
    public Rectangle getCollisionRectangle() {
        return this.collisionRectangle;
    }
}
