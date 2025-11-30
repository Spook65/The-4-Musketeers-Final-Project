package FinalProject.Managers;

import FinalProject.Interactables.Characters.InteractionBehavior.DialogueBehavior;
import FinalProject.Interactables.Characters.InteractionBehavior.DialogueThenShopBehavior;
import FinalProject.Interactables.Characters.InteractionBehavior.InteractionBehavior;
import FinalProject.Interactables.Characters.InteractionBehavior.ShopBehavior;
import FinalProject.Interactables.Characters.Npc;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.HashMap;

public final class NpcManager {
    private final HashMap<String, Npc> npcs = new HashMap<String, Npc>();

    public NpcManager(TiledMap tiledMap){
        MapLayer mapLayer = tiledMap.getLayers().get("Characters");
        if (mapLayer == null) return;

        for (MapObject object : mapLayer.getObjects()) {
            if (object instanceof RectangleMapObject){
                RectangleMapObject rectangleMapObject = (RectangleMapObject) object;
                Rectangle rectangle = rectangleMapObject.getRectangle();

                String npcName = object.getName();

                InteractionBehavior behavior;
                boolean isShop = false;

                if ("Mr.Moncler".equalsIgnoreCase(npcName)
                    || "Mr Moncler".equalsIgnoreCase(npcName)
                    || "Moncler".equalsIgnoreCase(npcName)) {
                    behavior = new ShopBehavior();
                    isShop = true;
                } else {
                    behavior = new DialogueBehavior(npcName);
                }

                Npc npc = new Npc(npcName, behavior, isShop);
                npc.setPosition(rectangle.getCenter(new Vector2()));

                npcs.put(npc.getName(), npc);
            }
        }

        System.out.println("Successfully loaded Npc Manager");
    }

    public void draw(SpriteBatch spriteBatch){
        for (Npc npc : npcs.values()){
            npc.draw(spriteBatch);
        }
    }

    public void update(float delta){
        for (Npc npc : npcs.values()){
            npc.update(delta);
        }
    }

    public void add(Npc npc){
        npcs.put(npc.getName(), npc);
    }

    public Npc getNpc(String name){
        return npcs.get(name);
    }

    public HashMap<String, Npc> getNpcs(){
        return this.npcs;
    }
}
