package FinalProject;

import FinalProject.Loot.Item;
import FinalProject.Managers.TextureManager;
import FinalProject.Player.Inventory;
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
    
    private UIUtilities(){}  // Prevents instantiation.

    public static void init(SpriteBatch spriteBatch){
        items = new Array<>();
        if (UIUtilities.spriteBatch == null){
            UIUtilities.spriteBatch = spriteBatch;
        }
    }
    
    public static void setPlayerInventory(Inventory inventory) {
        playerInventory = inventory;
    }

    public static void drawPlayerProgressBar(Texture emptyBar, Texture fillBar, Vector2 position, float progress) {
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

    public static void drawDialogueBox(String dialogue){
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

        // Draw box background
        spriteBatch.draw(searchBox, boxPosition.x, boxPosition.y, searchBoxWidth, searchBoxHeight);

        // Draw empty slots INSIDE the box
        int paddingX = 65;
        int paddingY = 187;
        int startX = (int) (boxPosition.x + paddingX);
        int startY = (int) (boxPosition.y + searchBoxHeight - paddingY);

        lootSlotBounds.clear();
        // Draw rows and columns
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
                // Draw yellow/gold border for selected item
                spriteBatch.setColor(1f, 0.85f, 0f, 1f);
                spriteBatch.draw(emptySlot, slotX - 4, slotY - 4, emptySlotWidth + 8, emptySlotHeight + 8);
                spriteBatch.setColor(1f, 1f, 1f, 1f);
            }
            
            spriteBatch.draw(items.get(i).getTexture(), slotX, slotY, emptySlotWidth, emptySlotHeight);
            
            
            //draw weight info
            font.getData().setScale(0.8f);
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
                    // This is the slot currently being searched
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
                    int srcY = Math.round(texH * progress); // crop from the top downward

                    int visibleHeight = Math.round(emptySlotHeight * (1 - progress));

                    spriteBatch.draw(
                        questionMarkFill,
                        slotX, slotY,
                        emptySlotWidth, visibleHeight,   // destination size
                        0, srcY, texW, srcH,             // source rectangle (cropping top part)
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
            float buttonWidth = 200;
            float buttonHeight = 60;
            float buttonX = boxPosition.x + (searchBoxWidth - buttonWidth) / 2;
            float buttonY = boxPosition.y + 30;
            
            addButtonBounds.set(buttonX, buttonY, buttonWidth, buttonHeight);
            
            // Check if item can be added
            boolean canAdd = playerInventory != null && playerInventory.canAddItem(selectedItem);
            
            // Draw button background
            if (canAdd) {
                spriteBatch.setColor(0.2f, 0.8f, 0.2f, 0.9f); // Green
            } else {
                spriteBatch.setColor(0.8f, 0.2f, 0.2f, 0.9f); // Red
            }
            spriteBatch.draw(buttonBase, buttonX, buttonY, buttonWidth, buttonHeight);
            spriteBatch.setColor(1f, 1f, 1f, 1f);
            
            // Draw button border
            spriteBatch.setColor(1f, 1f, 1f, 1f);
            spriteBatch.draw(emptySlot, buttonX - 2, buttonY - 2, buttonWidth + 4, buttonHeight + 4);
            spriteBatch.setColor(1f, 1f, 1f, 1f);
            
            // Draw button text
            font.getData().setScale(1.2f);
            font.setColor(Color.WHITE);
            String buttonText = canAdd ? "Add to Inventory" : "Too Heavy!";
            GlyphLayout layout = new GlyphLayout(font, buttonText);
            float textX = buttonX + (buttonWidth - layout.width) / 2;
            float textY = buttonY + (buttonHeight + layout.height) / 2;
            font.draw(spriteBatch, buttonText, textX, textY);
            
            // Draw item info below button
            font.getData().setScale(1.0f);
            font.setColor(Color.YELLOW);
            String itemInfo = String.format("%s (%.1fg)", selectedItem.getName(), selectedItem.getItemWeight());
            GlyphLayout infoLayout = new GlyphLayout(font, itemInfo);
            float infoX = buttonX + (buttonWidth - infoLayout.width) / 2;
            float infoY = buttonY - 10;
            font.draw(spriteBatch, itemInfo, infoX, infoY);
            
            font.getData().setScale(1.0f);
        }
        
        font.setColor(Color.WHITE);
    }
    
    public interface OnItemRemovedCallback {
        void onItemRemoved(int index);
    }
    
    private static OnItemRemovedCallback itemRemovedCallback = null;
    
    public static void setOnItemRemovedCallback(OnItemRemovedCallback callback) {
        itemRemovedCallback = callback;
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
                        // Deselect if clicking same item
                        selectedItem = null;
                        selectedItemIndex = -1;
                        showAddButton = false;
                        System.out.println("Deselected item");
                    } else {
                        // Select new item
                        selectedItem = items.get(i);
                        selectedItemIndex = i;
                        showAddButton = true;
                        System.out.println("Selected: " + selectedItem.getName());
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
                        if (itemRemovedCallback != null) {
                            itemRemovedCallback.onItemRemoved(removedIndex);
                        }
                        
                        items.removeIndex(selectedItemIndex);
                        selectedItem = null;
                        selectedItemIndex = -1;
                        showAddButton = false;
                    } else {
                        System.out.println("Cannot add - inventory too heavy!");
                    }
                }
            } else if (!clickedItem && showAddButton) {
                // Clicked outside items and button, deselect
                selectedItem = null;
                selectedItemIndex = -1;
                showAddButton = false;
                System.out.println("Clicked outside, deselected");
            }
        }
    }

    public static void passContainer(Array<Item> items){
        UIUtilities.items = items;
        selectedItem = null;
        selectedItemIndex = -1;
        showAddButton = false;
        lootSlotBounds.clear();
    }

    public static void dispose() {
        UIUtilities.spriteBatch = null;
        UIUtilities.items = null;
        selectedItem = null;
        selectedItemIndex = -1;
        showAddButton = false;
        lootSlotBounds.clear();
        itemRemovedCallback = null;
    }
}