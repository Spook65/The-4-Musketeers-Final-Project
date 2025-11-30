package FinalProject;

import FinalProject.Interactables.Characters.Npc;
import FinalProject.Loot.Item;
import FinalProject.Managers.TextureManager;
import FinalProject.Player.Inventory;
import FinalProject.Player.Player;
import FinalProject.Player.PlayerStats;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import com.badlogic.gdx.utils.Array;

public final class ShopSystem {

    private enum State {
        CLOSED,
        ROOT_MENU,
        BUY,
        SELL,
        UPGRADE,
        BUY_CONFIRM,
        SELL_CONFIRM,
        UPGRADE_CONFIRM
    }

    private enum UpgradeStat {
        LEVEL,
        DEXTERITY,
        LUCK,
        CHARISMA
    }

    private static State state = State.CLOSED;

    private static Player player;
    private static Npc npc;


    private static boolean initialized = false;
    private static Texture pixel;
    private static Texture xIcon;
    private static BitmapFont titleFont;
    private static BitmapFont font;

    private static Rectangle panelBounds;

    private static Rectangle rootBuyBounds;
    private static Rectangle rootSellBounds;
    private static Rectangle rootUpgradeBounds;

    private static Rectangle backBounds;

    private static Rectangle closeBounds;

    private static Rectangle listBounds;

    private static Array<Item> merchantItems;

    private static final float SELL_RATE = 0.20f;      // selling gives 20% of item value
    private static final float CHARISMA_DISCOUNT = 0.05f; // 5% cheaper per Charisma level (min 50%)

    private static final int MAX_STAT_LEVEL = 10;

    private static Item pendingItem;
    private static int pendingPrice;
    private static UpgradeStat pendingUpgradeStat;
    private static String confirmLine1;
    private static String confirmLine2;

    private ShopSystem() { }

    public static void open(Npc npcParam, Player playerParam) {
        ensureInit();
        player = playerParam;
        npc = npcParam;
        if (state == State.CLOSED) {
            state = State.ROOT_MENU;
        }
    }

    public static void close() {
        state = State.CLOSED;
        player = null;
        npc = null;
        pendingItem = null;
        pendingUpgradeStat = null;
    }

    public static boolean isOpen() {
        return state != State.CLOSED;
    }

    public static void update(float delta) {
        if (state == State.CLOSED) return;
        handleInput();
    }

    public static void draw(SpriteBatch batch) {
        if (state == State.CLOSED) return;
        ensureInit();

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        batch.setColor(0f, 0f, 0f, 0.65f);
        batch.draw(pixel, 0, 0, w, h);
        batch.setColor(1f, 1f, 1f, 1f);

        batch.setColor(0.1f, 0.1f, 0.1f, 0.95f);
        batch.draw(pixel, panelBounds.x, panelBounds.y, panelBounds.width, panelBounds.height);

        batch.setColor(1f, 1f, 1f, 0.2f);
        batch.draw(pixel,
            panelBounds.x,
            panelBounds.y + panelBounds.height - 8,
            panelBounds.width, 8);
        batch.setColor(1f, 1f, 1f, 1f);

        String title = (npc != null ? npc.getName() : "Shop");
        GlyphLayout tl = new GlyphLayout(titleFont, title);
        float tx = panelBounds.x + panelBounds.width / 2f - tl.width / 2f;
        float ty = panelBounds.y + panelBounds.height - 30f;
        titleFont.draw(batch, tl, tx, ty);

        if (player != null) {
            Inventory inv = player.getInventory();
            String coinsText = "Coins: " + inv.getCoins();
            GlyphLayout c = new GlyphLayout(font, coinsText);
            font.draw(batch, c, panelBounds.x + 25f,
                panelBounds.y + panelBounds.height - 70f);
        }

        if (xIcon != null) {
            batch.draw(xIcon,
                closeBounds.x, closeBounds.y,
                closeBounds.width, closeBounds.height);
        }

        switch (state) {
            case ROOT_MENU:
                drawRootMenu(batch);
                break;
            case BUY:
                drawBuyMenu(batch);
                break;
            case SELL:
                drawSellMenu(batch);
                break;
            case UPGRADE:
                drawUpgradeMenu(batch);
                break;
            case BUY_CONFIRM:
                drawBuyMenu(batch);
                drawConfirmDialog(batch);
                break;
            case SELL_CONFIRM:
                drawSellMenu(batch);
                drawConfirmDialog(batch);
                break;
            case UPGRADE_CONFIRM:
                drawUpgradeMenu(batch);
                drawConfirmDialog(batch);
                break;
            default:
                break;
        }
    }



    private static void ensureInit() {
        if (initialized) return;
        initialized = true;

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(Gdx.files.internal("Fonts/toxigenesis bd.otf"));

        FreeTypeFontGenerator.FreeTypeFontParameter titleParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        titleParam.size = 48;
        titleParam.color = Color.WHITE;
        titleParam.shadowColor = new Color(0, 0, 0, 0.8f);
        titleParam.shadowOffsetX = 2;
        titleParam.shadowOffsetY = 2;

        FreeTypeFontGenerator.FreeTypeFontParameter fontParam =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        fontParam.size = 28;
        fontParam.color = Color.WHITE;
        fontParam.shadowColor = new Color(0, 0, 0, 0.8f);
        fontParam.shadowOffsetX = 2;
        fontParam.shadowOffsetY = 2;

        titleFont = generator.generateFont(titleParam);
        font = generator.generateFont(fontParam);
        generator.dispose();

        xIcon = TextureManager.get("Xicon");

        layout();
        generateMerchantItems();
    }

    private static void layout() {
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        float panelW = w * 0.7f;
        float panelH = h * 0.7f;
        float panelX = w / 2f - panelW / 2f;
        float panelY = h / 2f - panelH / 2f;
        panelBounds = new Rectangle(panelX, panelY, panelW, panelH);

        float btnW = panelW * 0.35f;
        float btnH = 60f;
        float btnX = panelX + panelW / 2f - btnW / 2f;
        float centerY = panelY + panelH * 0.55f;
        float spacing = btnH + 20f;

        rootBuyBounds     = new Rectangle(btnX, centerY + spacing, btnW, btnH);
        rootSellBounds    = new Rectangle(btnX, centerY,           btnW, btnH);
        rootUpgradeBounds = new Rectangle(btnX, centerY - spacing, btnW, btnH);

        float backW = 200f;
        float backH = 55f;
        float backX = panelX + 30f;
        float backY = panelY + 30f;
        backBounds = new Rectangle(backX, backY, backW, backH);

        float xSize = 40f;
        closeBounds = new Rectangle(panelX + 20f,
            panelY + panelH - xSize - 20f,
            xSize, xSize);

        float listW = panelW * 0.8f;
        float listH = panelH * 0.55f;
        float listX = panelX + panelW / 2f - listW / 2f;
        float listY = panelY + 60f;
        listBounds = new Rectangle(listX, listY, listW, listH);
    }



    private static void generateMerchantItems() {
        merchantItems = new Array<Item>();

        class RingTemplate {
            String name;
            int valuePerWeight;
            RingTemplate(String n, int v) { name = n; valuePerWeight = v; }
        }

        RingTemplate[] templates = new RingTemplate[] {
            new RingTemplate("Gold Ring",             10),
            new RingTemplate("Diamond Silver Ring",   15),
            new RingTemplate("Sapphire Gold Ring",    18),
            new RingTemplate("Emerald Gold Ring",     18),
            new RingTemplate("Ruby Gold Ring",        18),
            new RingTemplate("Diamond Gold Ring",     25)
        };

        for (RingTemplate t : templates) {
            int weight = MathUtils.random(1, 10); // 1–10
            int basePrice = weight * t.valuePerWeight;
            Item item = new Item(t.name, basePrice, weight, 1);
            merchantItems.add(item);
        }
    }



    private static void drawRootMenu(SpriteBatch batch) {
        drawMenuButton(batch, rootBuyBounds,  "Buy Items");
        drawMenuButton(batch, rootSellBounds, "Sell Items");
        drawMenuButton(batch, rootUpgradeBounds, "Upgrade Stats");
    }

    private static void drawMenuButton(SpriteBatch batch, Rectangle bounds, String text) {

        batch.setColor(0.15f, 0.15f, 0.15f, 0.95f);
        batch.draw(pixel, bounds.x, bounds.y, bounds.width, bounds.height);

        batch.setColor(1f, 1f, 1f, 0.25f);
        batch.draw(pixel, bounds.x, bounds.y + bounds.height - 6, bounds.width, 6);

        float mx = Gdx.input.getX();
        float my = Gdx.graphics.getHeight() - Gdx.input.getY();

        if (bounds.contains(mx, my)) {
            batch.setColor(1f, 1f, 1f, 0.2f);
            batch.draw(pixel, bounds.x - 4, bounds.y - 4,
                bounds.width + 8, bounds.height + 8);
        }

        batch.setColor(1f, 1f, 1f, 1f);

        GlyphLayout layout = new GlyphLayout(font, text);
        float tx = bounds.x + bounds.width / 2f - layout.width / 2f;
        float ty = bounds.y + bounds.height / 2f + layout.height / 2f;
        font.draw(batch, layout, tx, ty);
    }

    private static void drawBackButton(SpriteBatch batch) {
        drawMenuButton(batch, backBounds, "Back");
    }



    private static void drawBuyMenu(SpriteBatch batch) {
        float headerY = listBounds.y + listBounds.height + 40f;
        GlyphLayout header = new GlyphLayout(font, "Items for Sale");
        float hx = listBounds.x + listBounds.width / 2f - header.width / 2f;
        font.draw(batch, header, hx, headerY);

        if (merchantItems == null) return;

        float rowH = 90f;
        float y = listBounds.y + listBounds.height - rowH;

        for (int i = 0; i < merchantItems.size; i++) {
            if (y < listBounds.y) break;
            Item item = merchantItems.get(i);
            drawBuyRow(batch, item, listBounds.x, y, listBounds.width, rowH);
            y -= rowH + 10f;
        }

        drawBackButton(batch);
    }

    private static void drawBuyRow(SpriteBatch batch, Item item,
                                   float x, float y, float w, float h) {
        batch.setColor(0.12f, 0.12f, 0.12f, 0.9f);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(1f, 1f, 1f, 1f);

        float padding = 10f;

        float imgSize = h - padding * 2f;
        Texture tex = item.getTexture();
        if (tex != null) {
            batch.draw(tex, x + padding, y + padding, imgSize, imgSize);
        } else {
            batch.setColor(0.2f, 0.2f, 0.2f, 1f);
            batch.draw(pixel, x + padding, y + padding, imgSize, imgSize);
            batch.setColor(1f, 1f, 1f, 1f);
        }

        float textX = x + padding + imgSize + 10f;
        float textY = y + h - padding;

        String name = item.getName();
        String weight = "Weight: " + item.getItemWeight();
        int priceValue = getBuyPrice(item);
        String price = "Price: " + priceValue + " coins";

        GlyphLayout lName = new GlyphLayout(font, name);
        GlyphLayout lWeight = new GlyphLayout(font, weight);
        GlyphLayout lPrice = new GlyphLayout(font, price);

        font.draw(batch, lName, textX, textY);
        font.draw(batch, lWeight, textX, textY - 30f);
        font.draw(batch, lPrice, textX, textY - 60f);
    }


    private static void drawSellMenu(SpriteBatch batch) {
        if (player == null) return;

        float headerY = listBounds.y + listBounds.height + 40f;
        GlyphLayout header = new GlyphLayout(font, "Sell Items from Inventory");
        float hx = listBounds.x + listBounds.width / 2f - header.width / 2f;
        font.draw(batch, header, hx, headerY);

        Inventory inv = player.getInventory();
        Array<Item> items = inv.getItems();
        float rowH = 90f;
        float y = listBounds.y + listBounds.height - rowH;

        for (int i = 0; i < items.size; i++) {
            if (y < listBounds.y) break;
            Item item = items.get(i);
            drawSellRow(batch, item, listBounds.x, y, listBounds.width, rowH);
            y -= rowH + 10f;
        }

        drawBackButton(batch);
    }

    private static void drawSellRow(SpriteBatch batch, Item item,
                                    float x, float y, float w, float h) {
        batch.setColor(0.12f, 0.12f, 0.12f, 0.9f);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(1f, 1f, 1f, 1f);

        float padding = 10f;

        float imgSize = h - padding * 2f;
        Texture tex = item.getTexture();
        if (tex != null) {
            batch.draw(tex, x + padding, y + padding, imgSize, imgSize);
        } else {
            batch.setColor(0.2f, 0.2f, 0.2f, 1f);
            batch.draw(pixel, x + padding, y + padding, imgSize, imgSize);
            batch.setColor(1f, 1f, 1f, 1f);
        }

        float textX = x + padding + imgSize + 10f;
        float textY = y + h - padding;

        int sellPrice = getSellPrice(item);

        String name = item.getName() + " x" + item.getAmount();
        String price = "Sell for: " + sellPrice + " coins";

        GlyphLayout lName = new GlyphLayout(font, name);
        GlyphLayout lPrice = new GlyphLayout(font, price);

        font.draw(batch, lName, textX, textY);
        font.draw(batch, lPrice, textX, textY - 30f);
    }


    private static void drawUpgradeMenu(SpriteBatch batch) {
        if (player == null) return;

        PlayerStats stats = player.getStats();

        float headerY = listBounds.y + listBounds.height + 40f;
        GlyphLayout header = new GlyphLayout(font, "Stat Upgrades");
        float hx = listBounds.x + listBounds.width / 2f - header.width / 2f;
        font.draw(batch, header, hx, headerY);

        float rowH = 80f;
        float y = listBounds.y + listBounds.height - rowH;

        drawUpgradeRow(batch, UpgradeStat.LEVEL,     "Level",
            stats.getLevel(),
            calcLevelCost(stats),
            "Overall effectiveness", y, rowH);
        y -= rowH + 10f;

        drawUpgradeRow(batch, UpgradeStat.DEXTERITY, "Dexterity",
            stats.getDexterity(),
            calcDexCost(stats),
            "Increases player speed", y, rowH);
        y -= rowH + 10f;

        drawUpgradeRow(batch, UpgradeStat.LUCK,      "Luck",
            stats.getLuck(),
            calcLuckCost(stats),
            "Better loot chances", y, rowH);
        y -= rowH + 10f;

        drawUpgradeRow(batch, UpgradeStat.CHARISMA,  "Charisma",
            stats.getCharisma(),
            calcCharCost(stats),
            "Reduces shop prices", y, rowH);

        drawBackButton(batch);
    }

    private static void drawUpgradeRow(SpriteBatch batch,
                                       UpgradeStat statId,
                                       String name,
                                       float currentValue,
                                       int cost,
                                       String description,
                                       float y, float h) {

        float x = listBounds.x;
        float w = listBounds.width;

        boolean isMax = currentValue >= MAX_STAT_LEVEL;

        batch.setColor(0.12f, 0.12f, 0.12f, 0.9f);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(1f, 1f, 1f, 1f);

        String label = name + " : " + (int)currentValue +
            (isMax ? " (MAX)" : "");
        String costText = isMax ? "Cost: --" : ("Cost: " + cost + " coins");
        GlyphLayout lLabel = new GlyphLayout(font, label);
        GlyphLayout lCost  = new GlyphLayout(font, costText);
        GlyphLayout lDesc  = new GlyphLayout(font, description);

        float padding = 15f;
        float textX = x + padding;
        float textY = y + h - padding;

        font.draw(batch, lLabel, textX, textY);
        font.draw(batch, lCost, textX, textY - 30f);
        font.draw(batch, lDesc, textX, textY - 60f);
    }


    private static void drawConfirmDialog(SpriteBatch batch) {
        float boxW = panelBounds.width * 0.55f;
        float boxH = panelBounds.height * 0.35f;
        float boxX = panelBounds.x + panelBounds.width / 2f - boxW / 2f;
        float boxY = panelBounds.y + panelBounds.height / 2f - boxH / 2f;

        batch.setColor(0.08f, 0.08f, 0.08f, 0.98f);
        batch.draw(pixel, boxX, boxY, boxW, boxH);
        batch.setColor(1f, 1f, 1f, 1f);

        String header = "Confirm";
        GlyphLayout h = new GlyphLayout(font, header);
        float hx = boxX + boxW / 2f - h.width / 2f;
        float hy = boxY + boxH - 30f;
        font.draw(batch, h, hx, hy);

        if (confirmLine1 != null) {
            GlyphLayout l1 = new GlyphLayout(font, confirmLine1);
            float x1 = boxX + boxW / 2f - l1.width / 2f;
            float y1 = boxY + boxH / 2f + 10f;
            font.draw(batch, l1, x1, y1);
        }
        if (confirmLine2 != null) {
            GlyphLayout l2 = new GlyphLayout(font, confirmLine2);
            float x2 = boxX + boxW / 2f - l2.width / 2f;
            float y2 = boxY + boxH / 2f - 25f;
            font.draw(batch, l2, x2, y2);
        }

        float btnW = 150f;
        float btnH = 60f;
        float spacing = 40f;
        float btnY = boxY + 30f;
        float centerX = boxX + boxW / 2f;

        Rectangle yesBounds = new Rectangle(centerX - btnW - spacing / 2f, btnY, btnW, btnH);
        Rectangle noBounds  = new Rectangle(centerX + spacing / 2f,        btnY, btnW, btnH);

        drawConfirmButton(batch, yesBounds, "Yes");
        drawConfirmButton(batch, noBounds,  "No");

    }

    private static void drawConfirmButton(SpriteBatch batch, Rectangle bounds, String text) {
        batch.setColor(0.15f, 0.15f, 0.15f, 0.95f);
        batch.draw(pixel, bounds.x, bounds.y, bounds.width, bounds.height);

        batch.setColor(1f, 1f, 1f, 0.20f);
        batch.draw(pixel, bounds.x, bounds.y + bounds.height - 8, bounds.width, 8);

        float mx = Gdx.input.getX();
        float my = Gdx.graphics.getHeight() - Gdx.input.getY();
        if (bounds.contains(mx, my)) {
            batch.setColor(1f, 1f, 1f, 0.25f);
            batch.draw(pixel,
                bounds.x - 4, bounds.y - 4,
                bounds.width + 8, bounds.height + 8);
        }

        batch.setColor(1f, 1f, 1f, 1f);
        GlyphLayout layout = new GlyphLayout(font, text);
        float tx = bounds.x + bounds.width / 2f - layout.width / 2f;
        float ty = bounds.y + bounds.height / 2f + layout.height / 2f;
        font.draw(batch, layout, tx, ty);
    }



    private static int getBuyPrice(Item item) {
        float base = item.getItemPrice();
        float multiplier = 1f;

        if (player != null) {
            PlayerStats stats = player.getStats();
            if (stats != null) {
                float charisma = stats.getCharisma();
                multiplier = 1f - CHARISMA_DISCOUNT * (charisma - 1f);
                if (multiplier < 0.5f) multiplier = 0.5f; // cap at 50% of base price
            }
        }

        return Math.round(base * multiplier);
    }

    private static int getSellPrice(Item item) {
        return Math.round(item.getItemPrice() * SELL_RATE);
    }



    private static int calcLevelCost(PlayerStats stats) {
        return 50 * stats.getLevel();
    }

    private static int calcDexCost(PlayerStats stats) {
        return 40 * (int)stats.getDexterity();
    }

    private static int calcLuckCost(PlayerStats stats) {
        return 40 * (int)stats.getLuck();
    }

    private static int calcCharCost(PlayerStats stats) {
        return 80 * (int)stats.getCharisma(); // Charisma is expensive
    }



    private static void handleInput() {
        if (state == State.CLOSED) return;

        // ESC behaviour
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            switch (state) {
                case ROOT_MENU:
                    close();
                    return;
                case BUY_CONFIRM:
                    state = State.BUY;
                    return;
                case SELL_CONFIRM:
                    state = State.SELL;
                    return;
                case UPGRADE_CONFIRM:
                    state = State.UPGRADE;
                    return;
                default:
                    state = State.ROOT_MENU;
                    return;
            }
        }

        float mx = Gdx.input.getX();
        float my = Gdx.graphics.getHeight() - Gdx.input.getY();

        if (Gdx.input.justTouched()) {

            if (closeBounds.contains(mx, my)) {
                close();
                return;
            }

            switch (state) {
                case ROOT_MENU:
                    handleRootClick(mx, my);
                    break;
                case BUY:
                    handleBuyClick(mx, my);
                    break;
                case SELL:
                    handleSellClick(mx, my);
                    break;
                case UPGRADE:
                    handleUpgradeClick(mx, my);
                    break;
                case BUY_CONFIRM:
                    handleBuyConfirmClick(mx, my);
                    break;
                case SELL_CONFIRM:
                    handleSellConfirmClick(mx, my);
                    break;
                case UPGRADE_CONFIRM:
                    handleUpgradeConfirmClick(mx, my);
                    break;
                default:
                    break;
            }
        }
    }

    private static void handleRootClick(float mx, float my) {
        if (rootBuyBounds.contains(mx, my)) {
            state = State.BUY;
        } else if (rootSellBounds.contains(mx, my)) {
            state = State.SELL;
        } else if (rootUpgradeBounds.contains(mx, my)) {
            state = State.UPGRADE;
        }
    }

    private static void handleBuyClick(float mx, float my) {
        if (player == null || merchantItems == null) return;

        if (backBounds.contains(mx, my)) {
            state = State.ROOT_MENU;
            return;
        }

        Inventory inv = player.getInventory();

        float rowH = 90f;
        float y = listBounds.y + listBounds.height - rowH;

        for (int i = 0; i < merchantItems.size; i++) {
            if (y < listBounds.y) break;

            Rectangle rowBounds = new Rectangle(listBounds.x, y, listBounds.width, rowH);
            if (rowBounds.contains(mx, my)) {
                Item shopItem = merchantItems.get(i);
                int price = getBuyPrice(shopItem);

                if (inv.getCoins() >= price && inv.canAddItem(shopItem)) {
                    pendingItem = shopItem;
                    pendingPrice = price;
                    confirmLine1 = "Buy " + shopItem.getName() + " for " + price + " coins?";
                    confirmLine2 = "Click Yes to purchase.";
                    state = State.BUY_CONFIRM;
                }
                break;
            }

            y -= rowH + 10f;
        }
    }

    private static void handleSellClick(float mx, float my) {
        if (player == null) return;

        if (backBounds.contains(mx, my)) {
            state = State.ROOT_MENU;
            return;
        }

        Inventory inv = player.getInventory();
        Array<Item> items = inv.getItems();

        float rowH = 90f;
        float y = listBounds.y + listBounds.height - rowH;

        for (int i = 0; i < items.size; i++) {
            if (y < listBounds.y) break;

            Rectangle rowBounds = new Rectangle(listBounds.x, y, listBounds.width, rowH);
            if (rowBounds.contains(mx, my)) {
                Item item = items.get(i);
                int sellPrice = getSellPrice(item);

                pendingItem = item;
                pendingPrice = sellPrice;
                confirmLine1 = "Sell " + item.getName() + " x" + item.getAmount();
                confirmLine2 = "for " + sellPrice + " coins?";
                state = State.SELL_CONFIRM;
                break;
            }

            y -= rowH + 10f;
        }
    }

    private static void handleUpgradeClick(float mx, float my) {
        if (player == null) return;

        if (backBounds.contains(mx, my)) {
            state = State.ROOT_MENU;
            return;
        }

        PlayerStats stats = player.getStats();
        float rowH = 80f;
        float y = listBounds.y + listBounds.height - rowH;

        Rectangle levelRow = new Rectangle(listBounds.x, y, listBounds.width, rowH);
        if (levelRow.contains(mx, my)) {
            if (stats.getLevel() < MAX_STAT_LEVEL) {
                pendingUpgradeStat = UpgradeStat.LEVEL;
                pendingPrice = calcLevelCost(stats);
                confirmLine1 = "Upgrade Level to " + (stats.getLevel() + 1) + "?";
                confirmLine2 = "Cost: " + pendingPrice + " coins.";
                state = State.UPGRADE_CONFIRM;
            }
            return;
        }
        y -= rowH + 10f;

        Rectangle dexRow = new Rectangle(listBounds.x, y, listBounds.width, rowH);
        if (dexRow.contains(mx, my)) {
            if (stats.getDexterity() < MAX_STAT_LEVEL) {
                pendingUpgradeStat = UpgradeStat.DEXTERITY;
                pendingPrice = calcDexCost(stats);
                confirmLine1 = "Upgrade Dexterity to " + (int)(stats.getDexterity() + 1) + "?";
                confirmLine2 = "Cost: " + pendingPrice + " coins.";
                state = State.UPGRADE_CONFIRM;
            }
            return;
        }
        y -= rowH + 10f;

        Rectangle luckRow = new Rectangle(listBounds.x, y, listBounds.width, rowH);
        if (luckRow.contains(mx, my)) {
            if (stats.getLuck() < MAX_STAT_LEVEL) {
                pendingUpgradeStat = UpgradeStat.LUCK;
                pendingPrice = calcLuckCost(stats);
                confirmLine1 = "Upgrade Luck to " + (int)(stats.getLuck() + 1) + "?";
                confirmLine2 = "Cost: " + pendingPrice + " coins.";
                state = State.UPGRADE_CONFIRM;
            }
            return;
        }
        y -= rowH + 10f;

        Rectangle charRow = new Rectangle(listBounds.x, y, listBounds.width, rowH);
        if (charRow.contains(mx, my)) {
            if (stats.getCharisma() < MAX_STAT_LEVEL) {
                pendingUpgradeStat = UpgradeStat.CHARISMA;
                pendingPrice = calcCharCost(stats);
                confirmLine1 = "Upgrade Charisma to " + (int)(stats.getCharisma() + 1) + "?";
                confirmLine2 = "Cost: " + pendingPrice + " coins.";
                state = State.UPGRADE_CONFIRM;
            }
        }
    }


    private static void handleBuyConfirmClick(float mx, float my) {
        if (player == null || pendingItem == null) {
            state = State.BUY;
            return;
        }

        Rectangle[] yesNo = getConfirmYesNoBounds();
        Rectangle yesBounds = yesNo[0];
        Rectangle noBounds  = yesNo[1];

        if (yesBounds.contains(mx, my)) {
            Inventory inv = player.getInventory();
            if (inv.getCoins() >= pendingPrice && inv.canAddItem(pendingItem)) {
                if (inv.removeCoins(pendingPrice)) {
                    Item itemCopy = new Item(
                        pendingItem.getName(),
                        pendingItem.getItemPrice(),
                        pendingItem.getItemWeight(),
                        pendingItem.getAmount()
                    );
                    inv.addItem(itemCopy);
                }
            }
            state = State.BUY;
        } else if (noBounds.contains(mx, my)) {
            state = State.BUY;
        }
    }

    private static void handleSellConfirmClick(float mx, float my) {
        if (player == null || pendingItem == null) {
            state = State.SELL;
            return;
        }

        Rectangle[] yesNo = getConfirmYesNoBounds();
        Rectangle yesBounds = yesNo[0];
        Rectangle noBounds  = yesNo[1];

        if (yesBounds.contains(mx, my)) {
            Inventory inv = player.getInventory();
            inv.addCoins(pendingPrice);
            inv.removeItem(pendingItem);
            state = State.SELL;
        } else if (noBounds.contains(mx, my)) {
            state = State.SELL;
        }
    }

    private static void handleUpgradeConfirmClick(float mx, float my) {
        if (player == null || pendingUpgradeStat == null) {
            state = State.UPGRADE;
            return;
        }

        Rectangle[] yesNo = getConfirmYesNoBounds();
        Rectangle yesBounds = yesNo[0];
        Rectangle noBounds  = yesNo[1];

        PlayerStats stats = player.getStats();
        Inventory inv = player.getInventory();

        if (yesBounds.contains(mx, my)) {
            if (inv.getCoins() >= pendingPrice) {
                inv.removeCoins(pendingPrice);

                switch (pendingUpgradeStat) {
                    case LEVEL:
                        if (stats.getLevel() < MAX_STAT_LEVEL) {
                            stats.setLevel(stats.getLevel() + 1);
                        }
                        break;
                    case DEXTERITY:
                        if (stats.getDexterity() < MAX_STAT_LEVEL) {
                            stats.setDexterity(stats.getDexterity() + 1f);
                        }
                        break;
                    case LUCK:
                        if (stats.getLuck() < MAX_STAT_LEVEL) {
                            stats.setLuck(stats.getLuck() + 1f);
                        }
                        break;
                    case CHARISMA:
                        if (stats.getCharisma() < MAX_STAT_LEVEL) {
                            stats.setCharisma(stats.getCharisma() + 1f);
                        }
                        break;
                }
            }
            state = State.UPGRADE;
        } else if (noBounds.contains(mx, my)) {
            state = State.UPGRADE;
        }
    }

    private static Rectangle[] getConfirmYesNoBounds() {
        float boxW = panelBounds.width * 0.55f;
        float boxH = panelBounds.height * 0.35f;
        float boxX = panelBounds.x + panelBounds.width / 2f - boxW / 2f;
        float boxY = panelBounds.y + panelBounds.height / 2f - boxH / 2f;

        float btnW = 150f;
        float btnH = 60f;
        float spacing = 40f;
        float btnY = boxY + 30f;
        float centerX = boxX + boxW / 2f;

        Rectangle yesBounds = new Rectangle(centerX - btnW - spacing / 2f, btnY, btnW, btnH);
        Rectangle noBounds  = new Rectangle(centerX + spacing / 2f,        btnY, btnW, btnH);

        return new Rectangle[]{ yesBounds, noBounds };
    }


    public static void dispose() {
        if (pixel != null) pixel.dispose();
        if (font != null) font.dispose();
        if (titleFont != null) titleFont.dispose();
        pixel = null;
        font = null;
        titleFont = null;
        initialized = false;
    }
}
