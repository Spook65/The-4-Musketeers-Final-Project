package FinalProject;

import FinalProject.Loot.Item;
import FinalProject.Managers.TextureManager;
import FinalProject.Player.Inventory;
import FinalProject.Player.Player;
import FinalProject.Systems.LootSearchSystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;

public final class UIUtilities {
    private static final float WINDOW_WIDTH = 1296;
    private static final float WINDOW_HEIGHT = 980;
    private static final BitmapFont font = FontGenerator.getFont();
    private static Array<Item> items;
    private static SpriteBatch spriteBatch;
    private static Inventory playerInventory;

    private static Item selectedItem = null;
    private static int selectedItemIndex = -1;
    private static Array<Rectangle> lootSlotBounds = new Array<>();
    private static Rectangle addButtonBounds = new Rectangle();
    private static boolean showAddButton = false;

    private static Item selectedInventoryItem = null;
    private static int selectedInventoryItemIndex = -1;
    private static Array<Rectangle> inventorySlotBounds = new Array<>();
    private static Rectangle dropButtonBounds = new Rectangle();
    private static boolean showDropButton = false;

    private static String notificationText = "";
    private static float notificationTime = 0f;   // seconds left to show
    private static float NOTIFICATION_DURATION = 3f; // show for 3 seconds

    private static float interactPulseTime = 0f;

    private static int ruralHouseNumber =  0;
    private static int japanHouseNumber =  0;


    private UIUtilities(){}  // Prevents instantiation.

    public static void init(SpriteBatch spriteBatch){
        items = new Array<>();
        if (UIUtilities.spriteBatch == null){
            UIUtilities.spriteBatch = spriteBatch;
        }
    }

    public static void changeSpriteBatch(SpriteBatch spriteBatch){
        UIUtilities.spriteBatch = null;
        UIUtilities.spriteBatch = spriteBatch;
    }

    public static void setPlayerInventory(Inventory inventory) {
        playerInventory = inventory;
    }

    public static void drawPlayerProgressBar(SpriteBatch spriteBatch, Texture emptyBar, Texture fillBar, Vector2 position, float progress) {
        float emptyOffsetX = -12;
        float emptyOffsetY = 65;
        float fillOffsetX = emptyOffsetX + 9.75f;
        float fillOffsetY = emptyOffsetY + 12.5f;
        float fillBarWidth = fillBar.getWidth();
        float fillBarHeight = fillBar.getHeight();

        // Draw empty bar.
        spriteBatch.draw(emptyBar, position.x + emptyOffsetX, position.y + emptyOffsetY);

        // Draw fill bar.
        spriteBatch.draw(fillBar,
            position.x + fillOffsetX, position.y + fillOffsetY,
            0, 0,
            (int)(fillBarWidth * progress),
            (int)fillBarHeight);
    }

    public static void drawRobberyTimeBar(SpriteBatch spriteBatch, float progress) {
        Texture barBackground = TextureManager.get("UI-561");
        Texture progressBar = TextureManager.get("UI-575");
//
        float scaleX = 5f;
        float scaleY = 2f;

        float scaledBgWidth = barBackground.getWidth() * scaleX;
        float scaledBgHeight = barBackground.getHeight() * scaleY;
        float scaledFillWidth = progressBar.getWidth() * scaleX + 40;
        float scaledFillHeight = progressBar.getHeight() * scaleY + 5;

        float barX = WINDOW_WIDTH / 2 - scaledBgWidth / 2;
        float barY = WINDOW_HEIGHT - 100;

        float fillOffsetX = 34;
        float fillOffsetY = 22;

        // Draw background
        spriteBatch.draw(barBackground,
            barX,
            barY,
            scaledBgWidth,
            scaledBgHeight
        );

        // Draw fill (clipped)
        spriteBatch.draw(progressBar,
            barX + fillOffsetX,
            barY + fillOffsetY,
            (scaledFillWidth * progress),
            scaledFillHeight
        );
    }


    public static void drawDialogueBox(String dialogue, SpriteBatch spriteBatch){
        Texture dialogueBox = TextureManager.get("UI-526");
        float dialoguePositionX = WINDOW_WIDTH / 9;
        float dialoguePositionY = -5;
        float boxWidth = dialogueBox.getWidth() * 15;
        float boxHeight = dialogueBox.getHeight() * 6;

        spriteBatch.draw(dialogueBox, dialoguePositionX, dialoguePositionY, boxWidth, boxHeight);

        float textPadding = 90f;
        float dialogueTextureBorder = 4;
        float textX = dialoguePositionX + textPadding + dialogueTextureBorder;
        float textY = dialoguePositionY + boxHeight - textPadding;

        float textAreaWidth = boxWidth - (textPadding * 2f);
        float textAreaHeight = boxHeight - (textPadding * 2f);

        GlyphLayout layout = new GlyphLayout();
        layout.setText(font, dialogue, Color.BLACK, textAreaWidth, Align.left, true);

        font.draw(spriteBatch, layout, textX, textY);
    }

    public static void drawLootSearchBox(SpriteBatch spriteBatch, Array<Item> items, int revealed, float progress) {
        if (spriteBatch == null){return;}
        Vector2 boxPosition = new Vector2();
        Texture searchBox = TextureManager.get("UI-394");
        Texture emptySlot = TextureManager.get("UI-72");
        Texture questionMarkFill = TextureManager.get("UI-1");
        Texture questionMarkEmpty = TextureManager.get("UI-64");
        Texture buttonBase = TextureManager.get("UI-1");

        float searchBoxWidth = 450;
        float searchBoxHeight = 600;
        boxPosition.x = WINDOW_WIDTH - searchBoxWidth - 15;
        boxPosition.y = WINDOW_HEIGHT - searchBoxHeight - 15;

        int emptySlotWidth = 100;
        int emptySlotHeight = 100;

        spriteBatch.draw(searchBox, boxPosition.x, boxPosition.y, searchBoxWidth, searchBoxHeight);

        int paddingX = 65;
        int paddingY = 187;
        int startX = (int) (boxPosition.x + paddingX);
        int startY = (int) (boxPosition.y + searchBoxHeight - paddingY);

        lootSlotBounds.clear();
        int totalSlots = items.size;
        int cols = 3;
        int rows = 1 + items.size / 3;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int index = r * cols + c;
                if (index >= totalSlots) break;

                float slotX = startX + c * (emptySlotWidth + 10);
                float slotY = startY - r * (emptySlotHeight + 10);

                spriteBatch.draw(emptySlot, slotX, slotY, emptySlotWidth, emptySlotHeight);
            }
        }

        int actualRevealed = Math.min(revealed, items.size);

        for (int i = 0; i < actualRevealed; i++) {
            int r = i / cols;
            int c = i % cols;

            int slotX = startX + c * (emptySlotWidth + 10);
            int slotY = startY - r * (emptySlotHeight + 10);

            lootSlotBounds.add(new Rectangle(slotX, slotY, emptySlotWidth, emptySlotHeight));

            if (i == selectedItemIndex) {
                spriteBatch.setColor(1f, 0.85f, 0f, 1f);
                spriteBatch.draw(emptySlot, slotX - 4, slotY - 4, emptySlotWidth + 8, emptySlotHeight + 8);
                spriteBatch.setColor(1f, 1f, 1f, 1f);
            }

            spriteBatch.draw(items.get(i).getTexture(), slotX, slotY, emptySlotWidth, emptySlotHeight);

            font.getData().setScale(0.6f);
            font.setColor(Color.YELLOW);
            String weightText = String.format("%.1fg", items.get(i).getItemWeight());
            font.draw(spriteBatch, weightText, slotX + 5, slotY + emptySlotHeight - 5);
            font.getData().setScale(1.0f);
        }

        if (actualRevealed < items.size) {
            for (int i = actualRevealed; i < items.size; i++) {
                int r = i / cols;
                int c = i % cols;

                int slotX = startX + c * (emptySlotWidth + 10);
                int slotY = startY - r * (emptySlotHeight + 10);

                if (i == actualRevealed) {
                    spriteBatch.draw(
                        questionMarkEmpty,
                        slotX, slotY,
                        emptySlotWidth, emptySlotHeight,
                        0, 0, questionMarkEmpty.getWidth(), questionMarkEmpty.getHeight(),
                        false, false
                    );

                    int texW = questionMarkFill.getWidth();
                    int texH = questionMarkFill.getHeight();
                    int srcH = Math.round(texH * (1 - progress));
                    int srcY = Math.round(texH * progress);
                    int visibleHeight = Math.round(emptySlotHeight * (1 - progress));

                    spriteBatch.draw(
                        questionMarkFill,
                        slotX, slotY,
                        emptySlotWidth, visibleHeight,
                        0, srcY, texW, srcH,
                        false, false
                    );
                } else {
                    spriteBatch.draw(
                        questionMarkEmpty,
                        slotX, slotY,
                        emptySlotWidth, emptySlotHeight,
                        0, 0, questionMarkEmpty.getWidth(), questionMarkEmpty.getHeight(),
                        false, false
                    );
                }
            }
        }

        if (selectedItem != null && showAddButton) {
            float buttonWidth = 220;
            float buttonHeight = 50;
            float buttonX = boxPosition.x + (searchBoxWidth - buttonWidth) / 2;
            float buttonY = boxPosition.y + 20;

            addButtonBounds.set(buttonX, buttonY, buttonWidth, buttonHeight);

            // Check if item can be added
            boolean canAdd = playerInventory != null && playerInventory.canAddItem(selectedItem);

            if (canAdd) {
                spriteBatch.setColor(0.2f, 0.8f, 0.2f, 0.9f);
            } else {
                spriteBatch.setColor(0.8f, 0.2f, 0.2f, 0.9f);
            }
            spriteBatch.draw(buttonBase, buttonX, buttonY, buttonWidth, buttonHeight);
            spriteBatch.setColor(1f, 1f, 1f, 1f);

            spriteBatch.setColor(1f, 1f, 1f, 1f);
            spriteBatch.draw(emptySlot, buttonX - 2, buttonY - 2, buttonWidth + 4, buttonHeight + 4);
            spriteBatch.setColor(1f, 1f, 1f, 1f);

            font.getData().setScale(0.8f);
            font.setColor(Color.WHITE);
            String buttonText = canAdd ? "Add to Inventory" : "Too Heavy!";
            GlyphLayout layout = new GlyphLayout(font, buttonText);
            float textX = buttonX + (buttonWidth - layout.width) / 2;
            float textY = buttonY + (buttonHeight + layout.height) / 2;
            font.draw(spriteBatch, buttonText, textX, textY);

            font.getData().setScale(0.65f);
            font.setColor(Color.YELLOW);
            String itemName = selectedItem.getName();
            if (itemName.length() > 20) {
                itemName = itemName.substring(0, 20) + "...";
            }
            String itemInfo = String.format("%s (%.1fg)", itemName, selectedItem.getItemWeight());
            GlyphLayout infoLayout = new GlyphLayout(font, itemInfo);
            float infoX = buttonX + (buttonWidth - infoLayout.width) / 2;
            float infoY = buttonY - 8;
            font.draw(spriteBatch, itemInfo, infoX, infoY);

            font.getData().setScale(1.0f);
        }

        font.setColor(Color.WHITE);
    }

    public static void drawInventoryUI(SpriteBatch spriteBatch) {
        if (spriteBatch == null || playerInventory == null) return;

        Texture inventoryBox = TextureManager.get("UI-394");
        Texture emptySlot = TextureManager.get("UI-72");
        Texture buttonBase = TextureManager.get("UI-1");

        float inventoryBoxWidth = 450;
        float inventoryBoxHeight = 600;
        float boxX = 15;
        float boxY = WINDOW_HEIGHT - inventoryBoxHeight - 15;

        int emptySlotWidth = 100;
        int emptySlotHeight = 100;

        spriteBatch.draw(inventoryBox, boxX, boxY, inventoryBoxWidth, inventoryBoxHeight);

        //draw title
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);
        GlyphLayout titleLayout = new GlyphLayout(font, "Inventory");
        float titleX = boxX + (inventoryBoxWidth - titleLayout.width) / 2;
        float titleY = boxY + inventoryBoxHeight - 40;
        font.draw(spriteBatch, "Inventory", titleX, titleY);
        font.getData().setScale(1.0f);

        font.getData().setScale(0.8f);
        font.setColor(Color.CYAN);
        String weightInfo = String.format("Weight: %.1f / %.1f g",
            playerInventory.getCurrentWeight(), playerInventory.getMaxWeight());
        GlyphLayout weightLayout = new GlyphLayout(font, weightInfo);
        float weightX = boxX + (inventoryBoxWidth - weightLayout.width) / 2;
        float weightY = boxY + 75;
        font.draw(spriteBatch, weightInfo, weightX, weightY);
        font.getData().setScale(1.0f);

        int paddingX = 65;
        int paddingY = 187;
        int startX = (int) (boxX + paddingX);
        int startY = (int) (boxY + inventoryBoxHeight - paddingY);

        inventorySlotBounds.clear();
        Array<Item> inventoryItems = playerInventory.getItems();

        int cols = 3;
        int rows = inventoryItems.size == 0 ? 0 : (inventoryItems.size + cols - 1) / cols;

        //draw inventory items
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int index = r * cols + c;
                if (index >= inventoryItems.size) break;

                float slotX = startX + c * (emptySlotWidth + 10);
                float slotY = startY - r * (emptySlotHeight + 10);

                //draw empty slot background
                spriteBatch.draw(emptySlot, slotX, slotY, emptySlotWidth, emptySlotHeight);

                inventorySlotBounds.add(new Rectangle(slotX, slotY, emptySlotWidth, emptySlotHeight));

                if (index == selectedInventoryItemIndex) {
                    spriteBatch.setColor(1f, 0.85f, 0f, 1f);
                    spriteBatch.draw(emptySlot, slotX - 4, slotY - 4, emptySlotWidth + 8, emptySlotHeight + 8);
                    spriteBatch.setColor(1f, 1f, 1f, 1f);
                }

                Item item = inventoryItems.get(index);
                spriteBatch.draw(item.getTexture(), slotX, slotY, emptySlotWidth, emptySlotHeight);

                font.getData().setScale(0.6f);
                font.setColor(Color.YELLOW);
                String weightText = String.format("%.1fg", item.getItemWeight());
                font.draw(spriteBatch, weightText, slotX + 5, slotY + emptySlotHeight - 5);
                font.getData().setScale(1.0f);
            }
        }

        if (inventoryItems.size == 0) {
            font.getData().setScale(1.2f);
            font.setColor(new Color(0.7f, 0.7f, 0.7f, 1f));
            GlyphLayout emptyLayout = new GlyphLayout(font, "No items");
            float emptyX = boxX + (inventoryBoxWidth - emptyLayout.width) / 2;
            float emptyY = boxY + inventoryBoxHeight / 2;
            font.draw(spriteBatch, "No items", emptyX, emptyY);
            font.getData().setScale(1.0f);
        }

        //draw drop button if selected
        if (selectedInventoryItem != null && showDropButton) {
        	float buttonWidth = 220;
            float buttonHeight = 50;
            float buttonX = boxX + (inventoryBoxWidth - buttonWidth) / 2;
            float buttonY = boxY + 110;

            dropButtonBounds.set(buttonX, buttonY, buttonWidth, buttonHeight);

            spriteBatch.setColor(0.8f, 0.2f, 0.2f, 0.9f);
            spriteBatch.draw(buttonBase, buttonX, buttonY, buttonWidth, buttonHeight);
            spriteBatch.setColor(1f, 1f, 1f, 1f);

            spriteBatch.draw(emptySlot, buttonX - 2, buttonY - 2, buttonWidth + 4, buttonHeight + 4);

            font.getData().setScale(0.8f);
            font.setColor(Color.WHITE);
            String buttonText = "Drop Item";
            GlyphLayout layout = new GlyphLayout(font, buttonText);
            float textX = buttonX + (buttonWidth - layout.width) / 2 - 40;
            float textY = buttonY + (buttonHeight + layout.height) / 2;
            font.draw(spriteBatch, buttonText, textX, textY);

            font.getData().setScale(0.65f);
            font.setColor(Color.YELLOW);
            String itemName = selectedInventoryItem.getName();
            if (itemName.length() > 20) {
                itemName = itemName.substring(0, 20) + "...";
            }
            String itemInfo = String.format("%s (%.1fg)", itemName, selectedInventoryItem.getItemWeight());
            GlyphLayout infoLayout = new GlyphLayout(font, itemInfo);
            float infoX = buttonX + (buttonWidth - infoLayout.width) / 2;
            float infoY = buttonY - 8;
            font.draw(spriteBatch, itemInfo, infoX, infoY);

            font.getData().setScale(1.0f);
        }

        font.setColor(Color.WHITE);
    }

    public static void drawInteractUI(SpriteBatch spriteBatch, Player player) {
        Vector2 position = new Vector2(player.getPosition().x + 29, player.getPosition().y + 4);
        Texture interactIcon1 = TextureManager.get("UI-26");
        Texture interactIcon2 = TextureManager.get("UI-27");
        float offsetX = -12;
        float offsetY = 65;

        interactPulseTime += Gdx.graphics.getDeltaTime();

        // Draw UI Icon
        if (interactPulseTime < 0.4f) {
            spriteBatch.draw(interactIcon1, position.x + offsetX, position.y + offsetY);
        } else if (interactPulseTime < 0.8f) {
            spriteBatch.draw(interactIcon2, position.x + offsetX - 4, position.y + offsetY);
        } else {
            interactPulseTime = 0f;
        }
    }

    public static void drawTextNotification(SpriteBatch spriteBatch) {
        notificationTime -= Gdx.graphics.getDeltaTime();

        if (notificationTime > 0 && !notificationText.isEmpty()){
            float x = Gdx.graphics.getWidth() / 2f - font.getRegion().getRegionWidth() / 2f;
            float y = Gdx.graphics.getHeight() / 2f;
            font.setColor(Color.CYAN);
            font.draw(spriteBatch, notificationText, x, y);
        }
        if (notificationTime < 0){
            notificationText = "";
        }
    }

    public static void setTextNotification(String text, float _notificationTime) {
        notificationText = text;
        notificationTime = _notificationTime;
    }

    public interface OnItemRemovedCallback {
        void onItemRemoved(int index);
    }

    public interface OnItemDroppedCallback {
        void onItemDropped(Item item, Vector2 playerPosition);
    }

    private static OnItemRemovedCallback itemRemovedCallback = null;
    private static OnItemDroppedCallback itemDroppedCallback = null;

    public static void setOnItemRemovedCallback(OnItemRemovedCallback callback) {
        itemRemovedCallback = callback;
    }

    public static void setOnItemDroppedCallback(OnItemDroppedCallback callback) {
        itemDroppedCallback = callback;
    }

    public static void handleLootSelection() {
        if (items == null || items.size == 0) return;

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

        // Handle item selection
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            boolean clickedItem = false;

            // Check if clicked on an item
            for (int i = 0; i < lootSlotBounds.size; i++) {
                Rectangle bounds = lootSlotBounds.get(i);
                if (bounds.contains(mouseX, mouseY)) {
                    if (selectedItemIndex == i) {
                        selectedItem = null;
                        selectedItemIndex = -1;
                        showAddButton = false;
                    } else {
                        selectedItem = items.get(i);
                        selectedItemIndex = i;
                        showAddButton = true;
                    }
                    clickedItem = true;
                    break;
                }
            }

            // Check if clicked on Add button
            if (showAddButton && addButtonBounds.contains(mouseX, mouseY)) {
                if (playerInventory != null && selectedItem != null) {
                    if (playerInventory.addItem(selectedItem)) {
                        System.out.println("Added to inventory: " + selectedItem.getName());

                        int removedIndex = selectedItemIndex;

                        // Remove from items array
                        items.removeIndex(selectedItemIndex);

                        // Notify LootSearchSystem to adjust revealed count
                        LootSearchSystem.onItemRemoved(removedIndex);

                        // Call the existing callback if needed
                        if (itemRemovedCallback != null) {
                            itemRemovedCallback.onItemRemoved(removedIndex);
                        }

                        selectedItem = null;
                        selectedItemIndex = -1;
                        showAddButton = false;
                    }
                }
            } else if (!clickedItem && showAddButton) {
                selectedItem = null;
                selectedItemIndex = -1;
                showAddButton = false;
            }
        }
    }

    public static void handleInventorySelection(Vector2 playerPosition) {
        if (playerInventory == null) return;

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            boolean clickedItem = false;

            for (int i = 0; i < inventorySlotBounds.size; i++) {
                Rectangle bounds = inventorySlotBounds.get(i);
                if (bounds.contains(mouseX, mouseY)) {
                    if (selectedInventoryItemIndex == i) {
                        selectedInventoryItem = null;
                        selectedInventoryItemIndex = -1;
                        showDropButton = false;
                    } else {
                        selectedInventoryItem = playerInventory.getItems().get(i);
                        selectedInventoryItemIndex = i;
                        showDropButton = true;
                    }
                    clickedItem = true;
                    break;
                }
            }

            if (showDropButton && dropButtonBounds.contains(mouseX, mouseY)) {
                if (selectedInventoryItem != null) {
                    if (itemDroppedCallback != null) {
                        itemDroppedCallback.onItemDropped(selectedInventoryItem, playerPosition);
                    }

                    playerInventory.removeItem(selectedInventoryItemIndex);

                    selectedInventoryItem = null;
                    selectedInventoryItemIndex = -1;
                    showDropButton = false;
                }
            } else if (!clickedItem && showDropButton) {
                selectedInventoryItem = null;
                selectedInventoryItemIndex = -1;
                showDropButton = false;
            }
        }
    }

    public static int grabANumber(String string){
        if (string.equals("rural")){
            ruralHouseNumber++;
            return ruralHouseNumber;
        } else if (string.equals("japantown")){
            japanHouseNumber++;
            return japanHouseNumber;
        }
        return 0;
    }

    public static void passContainer(Array<Item> items){
        UIUtilities.items = items;
        selectedItem = null;
        selectedItemIndex = -1;
        showAddButton = false;
        lootSlotBounds.clear();
    }

    public static void dispose() {
        spriteBatch = null;
        items = null;
        selectedItem = null;
        selectedItemIndex = -1;
        showAddButton = false;
        lootSlotBounds.clear();
        selectedInventoryItem = null;
        selectedInventoryItemIndex = -1;
        showDropButton = false;
        inventorySlotBounds.clear();
        itemRemovedCallback = null;
        itemDroppedCallback = null;
    }
}
