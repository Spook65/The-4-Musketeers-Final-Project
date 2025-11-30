package FinalProject.Player;

public class InventoryUI {
    private boolean visible = false;

    public void toggle() {
        visible = !visible;
    }

    public boolean isVisible() {
        return visible;
    }

    public void show() {
        visible = true;
    }

    public void hide() {
        visible = false;
    }

    public void close() {
        this.visible = false;
    }

    public void dispose() {
    }
}