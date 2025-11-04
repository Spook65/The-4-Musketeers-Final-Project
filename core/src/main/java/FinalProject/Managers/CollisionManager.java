package FinalProject.Managers;

import FinalProject.Interactables.Collidable;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class CollisionManager {
    private final Array<Rectangle> collisionRectangles = new Array<Rectangle>();
    private final Array<Collidable> dynamicCollidables = new Array<Collidable>();

    public CollisionManager(TiledMap tiledMap){
        MapLayer layer = tiledMap.getLayers().get("Collisions");
        for (MapObject object : layer.getObjects()){
            collisionRectangles.add(((RectangleMapObject) object).getRectangle());
        }

        // Add interactables bounds here
        MapLayer interactableLayer = tiledMap.getLayers().get("Lootables");
        for (MapObject object : interactableLayer.getObjects()){
            if ("loot_node".equals(object.getProperties().get("type", String.class))){
                // Ignore all loot_spawn interactable objects. No collision, just interactable.
                continue;
            }
            collisionRectangles.add(((RectangleMapObject) object).getRectangle());
        }

        System.out.println("Successfully loaded collisions in CollisionManager");
    }

    public void addCollisionRectangle(Rectangle rectangle){
        collisionRectangles.add(rectangle);
    }

    public void removeCollisionRectangle(Rectangle rectangle){
        collisionRectangles.removeValue(rectangle, true);
    }

    public void addDynamicCollidable(Collidable collidable){dynamicCollidables.add(collidable);}

    public boolean isCollide(Collidable self){
        for (Rectangle rectangle : collisionRectangles){
            if (self.getCollisionRectangle().overlaps(rectangle)){
                return true;
            }
        }

        for (Collidable collidable : dynamicCollidables){
            if (collidable == self){ continue; }
            if (self.getCollisionRectangle().overlaps(collidable.getCollisionRectangle())){
                System.out.println(self.getCollisionRectangle().overlaps(collidable.getCollisionRectangle()));
                return true;
            }
        }

        return false;
    }
}
