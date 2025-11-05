package FinalProject.Interactables;

import FinalProject.Interactions.DialogueInteraction;
import FinalProject.Managers.AnimationManager;
import FinalProject.Managers.SoundManager;
import FinalProject.Player.Player;
import FinalProject.UIUtilities;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Npc implements Interactable, Collidable {
    private String name;
    private String dialogue;
    private final Rectangle collisionRectangle;

    private final Animation<TextureRegion> currentAnimation;
    private final Animation<TextureRegion> idleAnimationUp;
    private final Animation<TextureRegion> idleAnimationRight;
    private final Animation<TextureRegion> idleAnimationLeft;
    private final Animation<TextureRegion> idleAnimationDown;
    private float animationTimer = 0f;

    private Vector2 position = new Vector2();

    public Npc(String name) {
        this.name = name;
        this.dialogue = "Hi, my name is " + name + ". It's very nice to meet you on this very bright sunny day." +
            " How may I assist you with today. Everything is basically done can't you see.";
        this.collisionRectangle = new Rectangle(position.x, position.y, 47, 84);

        idleAnimationUp =  AnimationManager.get(name + ".standing.up");
        idleAnimationRight =  AnimationManager.get(name + ".standing.right");
        idleAnimationLeft =  AnimationManager.get(name + ".standing.left");
        idleAnimationDown =  AnimationManager.get(name + ".standing.down");

        currentAnimation = idleAnimationDown;
    }

    @Override
    public boolean canInteract(Player player) {
        // Grow player's collision rectangle.
        float offset = 10;
        Rectangle expandedRectangle = new Rectangle(player.getPosition().x + offset, player.getPosition().y + offset, 47, 84);
        expandedRectangle.setCenter(player.getBounds().x + player.getBounds().width / 2,
            player.getBounds().y + player.getBounds().height / 2);  // Account for rectangle growing not from the center.

        return expandedRectangle.overlaps(collisionRectangle);
    }

    @Override
    public void interact(Player player) {
        DialogueInteraction.start(dialogue);
        System.out.println("Interacted");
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

    @Override
    public Rectangle getCollisionRectangle() {
        return this.collisionRectangle;
    }
}
