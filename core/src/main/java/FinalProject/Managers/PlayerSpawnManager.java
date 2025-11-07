package FinalProject.Managers;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.Objects;

public class PlayerSpawnManager {
    private Vector2 playerSpawnPosition;

    public PlayerSpawnManager(TiledMap tiledMap) {
        MapLayer mapLayer = tiledMap.getLayers().get("Player");
        if (mapLayer == null) return;

        for (MapObject object : mapLayer.getObjects()) {
            if (object instanceof RectangleMapObject rectangleMapObject) {
                Rectangle rectangle = rectangleMapObject.getRectangle();
                this.playerSpawnPosition = rectangle.getCenter(new Vector2());
                System.out.println("Found player spawn position.");
            }
        }
    }


    public Vector2 getPlayerSpawnPosition() { return this.playerSpawnPosition; }
}
