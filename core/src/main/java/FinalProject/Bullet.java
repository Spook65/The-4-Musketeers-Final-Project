package FinalProject;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public class Bullet {
    Texture texture;
    Vector2 position;
    Vector2 direction;
    Float velocity;

    public Bullet(Texture texture, Vector2 position, Vector2 direction, Float velocity) {
        this.texture = texture;
        this.position = new Vector2(position);
        this.direction = new Vector2(direction);
        if (this.direction.isZero()) {
            this.direction = new Vector2(0.5f, 0.5f);
        }
        this.velocity = velocity;
    }

    public void draw(SpriteBatch spriteBatch){
        spriteBatch.draw(texture, position.x, position.y, texture.getWidth(), texture.getHeight());
    }

    public void update(float delta){
        Vector2 moveBullet  = new Vector2(this.direction.x * velocity, this.direction.y * velocity);
        this.position.add(moveBullet);
    }

    public void dispose(){
        texture.dispose();
    }
}
