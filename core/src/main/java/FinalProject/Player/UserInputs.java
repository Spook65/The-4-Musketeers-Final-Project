package FinalProject.Player;

import FinalProject.Managers.KeybindManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class UserInputs {

    public static boolean isStatsPressed() {
        return Gdx.input.isKeyJustPressed(KeybindManager.getKey(KeybindManager.STATS));
    }

    public static boolean isUpPressed() {
        return Gdx.input.isKeyPressed(KeybindManager.getKey(KeybindManager.MOVE_UP));
    }

    public static boolean isDownPressed(){
        return Gdx.input.isKeyPressed(KeybindManager.getKey(KeybindManager.MOVE_DOWN));
    }

    public static boolean isLeftPressed(){
        return Gdx.input.isKeyPressed(KeybindManager.getKey(KeybindManager.MOVE_LEFT));
    }

    public static boolean isRightPressed(){
        return Gdx.input.isKeyPressed(KeybindManager.getKey(KeybindManager.MOVE_RIGHT));
    }

    public static boolean isInteractPressed(){
        return Gdx.input.isKeyJustPressed(KeybindManager.getKey(KeybindManager.INTERACT));
    }

    public static boolean isEscapePressed() {
        return Gdx.input.isKeyJustPressed(KeybindManager.getKey(KeybindManager.PAUSE));
    }

    public static boolean isPausedPressed(){
        return Gdx.input.isKeyPressed(KeybindManager.getKey(KeybindManager.PAUSE));
    }

    public static boolean isInventoryTogglePressed() {
        return Gdx.input.isKeyJustPressed(KeybindManager.getKey(KeybindManager.INVENTORY));
    }

    public static boolean isLeftMouseButtonPressed() {
        return Gdx.input.isButtonPressed(Input.Buttons.LEFT);
    }
}
