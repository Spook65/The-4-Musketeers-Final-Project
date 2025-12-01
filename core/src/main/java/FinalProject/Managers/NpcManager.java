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
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import FinalProject.Interactables.Characters.NpcData;

import java.util.HashMap;

public final class NpcManager {
    private final HashMap<String, Npc> npcs = new HashMap<String, Npc>();

    public NpcManager(TiledMap tiledMap){
        MapLayer mapLayer = tiledMap.getLayers().get("Characters");
        if (mapLayer == null) return;

        // Load JSON data
        Json json = new Json();
        FileHandle file = Gdx.files.internal("manifests/npcs.json");
        NpcData[] npcArray = json.fromJson(NpcData[].class, file.readString());

        for (MapObject object : mapLayer.getObjects()) {
            if (!(object instanceof RectangleMapObject)) continue;

            String npcName = object.getName();
            Rectangle rect = ((RectangleMapObject) object).getRectangle();

            // Find matching JSON entry
            NpcData data = null;
            for (NpcData d : npcArray) {
                if (d.name.equals(npcName)) {
                    data = d;
                    break;
                }
            }
            if (data == null) continue; // skip if no data

            InteractionBehavior behavior;
            if (data.isHasShop()) {
                behavior = new DialogueThenShopBehavior();
            } else {
                behavior = new DialogueBehavior(data.getDialogue());
            }

            Npc npc = new Npc(data.name, behavior, data.isHasShop());
            npc.setDialogue(data.getDialogue()); // set the dialogue
            npc.setPosition(rect.getCenter(new Vector2()));

            npcs.put(npc.getName(), npc);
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
