package FinalProject;
import FinalProject.Interactables.Characters.Npc;
import FinalProject.Loot.Item;
import FinalProject.Player.Inventory;
import FinalProject.Player.Player;
import FinalProject.Player.PlayerStats;
import FinalProject.ShopItem;
import FinalProject.ShopStock;
import FinalProject.ShopUpgradeItem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

public final class ShopSystem {

    private enum Mode {
        BUY,
        SELL,
        UPGRADES
    }

    private static boolean open = false;
    private static Player player;
    private static Npc npc;

    private static OrthographicCamera camera;
    private static Texture pixel;
    private static BitmapFont titleFont;
    private static BitmapFont font;
    private static boolean initialized = false;

    private static ShopStock stock;

    private static Rectangle boxBounds;
    private static Rectangle buyTabBounds;
    private static Rectangle sellTabBounds;
    private static Rectangle upgradesTabBounds;
    private static Rectangle leaveBounds;

    private static float listX;
    private static float listY;
    private static float listWidth;
    private static float rowHeight;

    private static Mode currentMode = Mode.BUY;

    private ShopSystem() {}

    public static void setCamera(OrthographicCamera cam) {
        camera = cam;
    }

    private static void init() {
        if (initialized) return;

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("Fonts/toxigenesis bd.otf"));

        FreeTypeFontGenerator.FreeTypeFontParameter titleParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParam.size = 56;
        titleParam.color = Color.WHITE;
        titleParam.shadowColor = new Color(0, 0, 0, 0.8f);
        titleParam.shadowOffsetX = 3;
        titleParam.shadowOffsetY = 3;

        FreeTypeFontGenerator.FreeTypeFontParameter fontParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        fontParam.size = 30;
        fontParam.color = Color.WHITE;
        fontParam.shadowColor = new Color(0, 0, 0, 0.7f);
        fontParam.shadowOffsetX = 2;
        fontParam.shadowOffsetY = 2;

        titleFont = generator.generateFont(titleParam);
        font = generator.generateFont(fontParam);
        generator.dispose();

        float boxW = w * 0.70f;
        float boxH = h * 0.65f;
        float boxX = w / 2f - boxW / 2f;
        float boxY = h / 2f - boxH / 2f;
        boxBounds = new Rectangle(boxX, boxY, boxW, boxH);

        float tabWidth = boxW / 4f;
        float tabHeight = 50f;
        float tabY = boxY + boxH - tabHeight - 10f;
        float tabX = boxX + 20f;

        buyTabBounds      = new Rectangle(tabX, tabY, tabWidth, tabHeight);
        sellTabBounds     = new Rectangle(tabX + tabWidth + 10f, tabY, tabWidth, tabHeight);
        upgradesTabBounds = new Rectangle(tabX + (tabWidth + 10f) * 2, tabY, tabWidth, tabHeight);

        leaveBounds = new Rectangle(
            boxX + boxW - 140f,
            boxY + 20f,
            120f,
            50f
        );

        // List area
        listX = boxX + 40f;
        listY = tabY - 40f;
        listWidth = boxW - 80f;
        rowHeight = 40f;

        stock = new ShopStock();

        initialized = true;
    }

    public static void open(Npc npcArg, Player playerArg) {
        if (npcArg == null || playerArg == null) return;
        if (!initialized) init();

        npc = npcArg;
        player = playerArg;
        currentMode = Mode.BUY;
        open = true;
    }

    public static void close() {
        open = false;
    }

    public static boolean isOpen() {
        return open;
    }

    public static void update(float delta) {
        if (!open || camera == null) return;
        handleInput();
    }

    public static void draw(SpriteBatch batch) {
        if (!open || camera == null) return;

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        batch.setColor(0, 0, 0, 0.6f);
        batch.draw(pixel, 0, 0, w, h);
        batch.setColor(1, 1, 1, 1);

        batch.setColor(0.12f, 0.12f, 0.12f, 0.95f);
        batch.draw(pixel, boxBounds.x, boxBounds.y, boxBounds.width, boxBounds.height);

        batch.setColor(1f, 1f, 1f, 0.20f);
        batch.draw(pixel,
            boxBounds.x,
            boxBounds.y + boxBounds.height - 8,
            boxBounds.width,
            8
        );
        batch.setColor(1f, 1f, 1f, 1f);

        String title = "Mr. Moncler's Shop";
        GlyphLayout tLayout = new GlyphLayout(titleFont, title);
        float tx = boxBounds.x + boxBounds.width / 2f - tLayout.width / 2f;
        float ty = boxBounds.y + boxBounds.height - 20f;
        titleFont.draw(batch, tLayout, tx, ty);

        font.getData().setScale(0.9f);
        String line1 = "Ah, welcome back, friend. Rings, upgrades, or looking to sell?";
        GlyphLayout l1 = new GlyphLayout(font, line1);
        float l1x = boxBounds.x + boxBounds.width / 2f - l1.width / 2f;
        float l1y = ty - 40f;
        font.draw(batch, l1, l1x, l1y);
        font.getData().setScale(1f);

        drawTab(batch, buyTabBounds, "Buy", currentMode == Mode.BUY);
        drawTab(batch, sellTabBounds, "Sell", currentMode == Mode.SELL);
        drawTab(batch, upgradesTabBounds, "Upgrades", currentMode == Mode.UPGRADES);

        if (player != null) {
            Inventory inv = player.getInventory();
            String coinsText = "Coins: " + inv.getCoins();
            GlyphLayout cL = new GlyphLayout(font, coinsText);
            font.draw(batch, cL, boxBounds.x + 40f, boxBounds.y + 40f + cL.height);
        }

        drawSmallButton(batch, leaveBounds, "Leave");

        switch (currentMode) {
            case BUY:
                drawBuyList(batch);
                break;
            case SELL:
                drawSellList(batch);
                break;
            case UPGRADES:
                drawUpgradeList(batch);
                break;
        }
    }

    private static void drawTab(SpriteBatch batch, Rectangle bounds, String label, boolean selected) {
        float alpha = selected ? 0.95f : 0.7f;

        batch.setColor(0.16f, 0.16f, 0.16f, alpha);
        batch.draw(pixel, bounds.x, bounds.y, bounds.width, bounds.height);

        batch.setColor(1f, 1f, 1f, 0.25f);
        batch.draw(pixel,
            bounds.x,
            bounds.y + bounds.height - 6,
            bounds.width,
            6
        );

        batch.setColor(1f, 1f, 1f, 1f);

        GlyphLayout layout = new GlyphLayout(font, label);
        float tx = bounds.x + bounds.width / 2f - layout.width / 2f;
        float ty = bounds.y + bounds.height / 2f + layout.height / 2f;
        font.draw(batch, layout, tx, ty);
    }

    private static void drawSmallButton(SpriteBatch batch, Rectangle bounds, String text) {
        batch.setColor(0.15f, 0.15f, 0.15f, 0.95f);
        batch.draw(pixel, bounds.x, bounds.y, bounds.width, bounds.height);

        batch.setColor(1f, 1f, 1f, 0.20f);
        batch.draw(pixel,
            bounds.x,
            bounds.y + bounds.height - 6,
            bounds.width,
            6
        );

        batch.setColor(1f, 1f, 1f, 1f);

        GlyphLayout layout = new GlyphLayout(font, text);
        float tx = bounds.x + bounds.width / 2f - layout.width / 2f;
        float ty = bounds.y + bounds.height / 2f + layout.height / 2f;
        font.draw(batch, layout, tx, ty);
    }


    private static void drawBuyList(SpriteBatch batch) {
        Array<ShopItem> items = stock.getItems();
        float y = listY;
        for (int i = 0; i < items.size; i++) {
            ShopItem item = items.get(i);
            drawRow(batch, i, y,
                item.getName()
                    + "  |  Price: " + item.getPrice()
                    + "  |  Weight: " + item.getWeight()
            );
            y -= rowHeight;
        }
    }

    private static void drawSellList(SpriteBatch batch) {
        if (player == null) return;
        Inventory inv = player.getInventory();
        Array<Item> items = inv.getItems();

        float y = listY;
        for (int i = 0; i < items.size; i++) {
            Item it = items.get(i);
            String text = it.getName()
                + " x" + it.getAmount()
                + "  |  Sell price: " + (int) it.getItemPrice();
            drawRow(batch, i, y, text);
            y -= rowHeight;
        }
    }

    private static void drawUpgradeList(SpriteBatch batch) {
        Array<ShopUpgradeItem> upgrades = stock.getUpgrades();
        float y = listY;
        for (int i = 0; i < upgrades.size; i++) {
            ShopUpgradeItem up = upgrades.get(i);
            String text = up.getName()
                + "  (Tier " + up.getTier() + ", +" + up.getAmount() + " "
                + up.getStatType().name().toLowerCase() + ")"
                + "  |  Price: " + up.getPrice();
            drawRow(batch, i, y, text);
            y -= rowHeight;
        }
    }

    private static void drawRow(SpriteBatch batch, int index, float y, String text) {
        float x = listX;
        float h = rowHeight - 6f;

        batch.setColor(0.10f, 0.10f, 0.10f, 0.85f);
        batch.draw(pixel, x, y - h, listWidth, h);
        batch.setColor(1f, 1f, 1f, 1f);

        GlyphLayout layout = new GlyphLayout(font, text);
        float tx = x + 10f;
        float ty = y - h / 2f + layout.height / 2f;
        font.draw(batch, layout, tx, ty);
    }


    private static void handleInput() {
        if (!Gdx.input.justTouched() || camera == null) return;

        Vector3 mouse = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mouse);

        float mx = mouse.x;
        float my = mouse.y;

        if (buyTabBounds.contains(mx, my)) {
            currentMode = Mode.BUY;
            return;
        }
        if (sellTabBounds.contains(mx, my)) {
            currentMode = Mode.SELL;
            return;
        }
        if (upgradesTabBounds.contains(mx, my)) {
            currentMode = Mode.UPGRADES;
            return;
        }

        if (leaveBounds.contains(mx, my)) {
            close();
            return;
        }

        // List click
        if (mx >= listX && mx <= listX + listWidth) {
            int index = (int) ((listY - my) / rowHeight);
            if (index < 0) return;

            switch (currentMode) {
                case BUY:
                    handleBuyClick(index);
                    break;
                case SELL:
                    handleSellClick(index);
                    break;
                case UPGRADES:
                    handleUpgradeClick(index);
                    break;
            }
        }
    }

    private static void handleBuyClick(int index) {
        if (player == null) return;
        Array<ShopItem> items = stock.getItems();
        if (index >= items.size) return;

        ShopItem shopItem = items.get(index);
        Inventory inv = player.getInventory();

        int price = shopItem.getPrice();
        if (inv.getCoins() < price) {
            System.out.println("Not enough coins to buy " + shopItem.getName());
            return;
        }

        Item newItem = new Item(
            shopItem.getName(),
            price,
            shopItem.getWeight(),
            1
        );

        if (!inv.canAddItem(newItem)) {
            System.out.println("Inventory too heavy to buy " + shopItem.getName());
            return;
        }

        if (inv.removeCoins(price)) {
            inv.addItem(newItem);
            System.out.println("Bought " + shopItem.getName() + " for " + price + " coins.");
        }
    }

    private static void handleSellClick(int index) {
        if (player == null) return;
        Inventory inv = player.getInventory();
        Array<Item> items = inv.getItems();
        if (index >= items.size) return;

        Item item = items.get(index);
        int sellPrice = (int) item.getItemPrice();

        inv.removeItem(item);
        inv.addCoins(sellPrice);

        System.out.println("Sold " + item.getName() + " for " + sellPrice + " coins.");
    }

    private static void handleUpgradeClick(int index) {
        if (player == null) return;
        Array<ShopUpgradeItem> upgrades = stock.getUpgrades();
        if (index >= upgrades.size) return;

        Inventory inv = player.getInventory();
        ShopUpgradeItem up = upgrades.get(index);

        int price = up.getPrice();
        if (inv.getCoins() < price) {
            System.out.println("Not enough coins to purchase upgrade: " + up.getName());
            return;
        }

        PlayerStats stats = player.getStats();

        switch (up.getStatType()) {
            case LEVEL:
                stats.increaseLevel((int) up.getAmount());
                break;
            case DEXTERITY:
                stats.increaseDexterity(up.getAmount());
                break;
            case LUCK:
                stats.increaseLuck(up.getAmount());
                break;
            case CHARISMA:
                stats.increaseCharisma(up.getAmount());
                break;
        }

        inv.removeCoins(price);
        upgrades.removeIndex(index);

        System.out.println("Purchased upgrade: " + up.getName());
    }
}
