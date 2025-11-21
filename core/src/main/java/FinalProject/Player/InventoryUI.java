package FinalProject.Player;

import FinalProject.Loot.Item;
import FinalProject.Managers.TextureManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;

public class InventoryUI {

    private final Inventory inventory;
    private final BitmapFont font;
    private boolean visible = false;

    private Texture inventoryBox;
    private Texture emptySlot;

    private final int slotsPerRow = 5;
    private final int slotSize = 80;
    private final int slotSpacing = 8;

    private float boxX, boxY, boxWidth, boxHeight;

    public InventoryUI(Inventory inv) {
        this.inventory = inv;

        font = new BitmapFont();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.3f);

        loadTextures();
        computePanelSize();
    }

    private void loadTextures() {
        inventoryBox = TextureManager.get("UI-394");
        emptySlot = TextureManager.get("UI-72");
    }


    public void close() {
        this.visible = false;
    }

    private void computePanelSize() {
        boxWidth = 550;
        boxHeight = 550;

        boxX = 15;
        boxY = 980 - boxHeight - 15;
    }

    public void toggle() {
        visible = !visible;
    }

    public boolean isVisible() {
        return visible;
    }

    public void draw(SpriteBatch batch) {
        if (!visible) return;

        batch.draw(inventoryBox, boxX, boxY, boxWidth, boxHeight);

        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, "INVENTORY", boxX + 190, boxY + boxHeight - 50);

        font.getData().setScale(1.2f);
        font.draw(batch, "Coins: " + inventory.getCoins(), boxX + 180, boxY + boxHeight - 75);

        // Display weight information
        String weightText = String.format("Weight: %.1f / %.1f",
            inventory.getCurrentWeight(), inventory.getMaxWeight());
        font.draw(batch, weightText, boxX + 180, boxY + boxHeight - 100);

        Array<Item> items = inventory.getItems();

        int paddingX = 58;
        int paddingY = 110 + slotSize;
        int startX = (int) (boxX + paddingX);
        int startY = (int) (boxY + boxHeight - paddingY);

        // Calculate rows dynamically based on actual item count
        int itemCount = items.size;
        int rows = (int) Math.ceil(itemCount / (float) slotsPerRow);

        // Draw only the slots needed for items
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < slotsPerRow; c++) {
                int slotIndex = r * slotsPerRow + c;
                if (slotIndex >= itemCount) break;

                float slotX = startX + c * (slotSize + slotSpacing);
                float slotY = startY - r * (slotSize + slotSpacing);

                batch.draw(emptySlot, slotX, slotY, slotSize, slotSize);

                Item item = items.get(slotIndex);
                Texture itemTexture = TextureManager.get(item.getName().toLowerCase());

                if (itemTexture != null) {
                    float iconPadding = 10;
                    batch.draw(itemTexture,
                        slotX + iconPadding,
                        slotY + iconPadding,
                        slotSize - iconPadding * 2,
                        slotSize - iconPadding * 2);
                }

                if (item.getAmount() > 1) {
                    font.getData().setScale(1.0f);
                    font.setColor(new Color(1f, 0.9f, 0.5f, 1f));
                    font.draw(batch, "x" + item.getAmount(), slotX + 5, slotY + 20);
                    font.getData().setScale(1.2f);
                    font.setColor(Color.WHITE);
                }
            }
        }

        font.getData().setScale(1.0f);
        font.setColor(new Color(0.8f, 0.8f, 0.8f, 1f));
        font.draw(batch, "Press I to close", boxX + 200, boxY + 40);
        font.getData().setScale(1.2f);
    }

    public void dispose() {
        font.dispose();
    }

}
