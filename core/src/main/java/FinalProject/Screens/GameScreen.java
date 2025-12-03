package FinalProject.Screens;

import FinalProject.Bullet;
import FinalProject.FontGenerator;
import FinalProject.Interactables.Characters.Npc;
import FinalProject.Systems.DialogueSystem;
import FinalProject.Systems.LockPickSystem;
import FinalProject.Interactables.LootNode;
import FinalProject.Managers.*;
import FinalProject.Player.Player;
import FinalProject.Player.PlayerInteraction;
import FinalProject.Player.PlayerStatsIO;
import FinalProject.Player.PlayerStats;
import FinalProject.Screens.StatsUI;
import FinalProject.Systems.LootSearchSystem;
import FinalProject.ShopSystem;
import FinalProject.UIUtilities;
import com.badlogic.gdx.Game;
import FinalProject.Player.UserInputs;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import FinalProject.Interactables.Interactable;

public class GameScreen implements Screen {

    private final Game game;

    private final Viewport viewport;
    private final SpriteBatch spriteBatch;
    private final TiledMap tiledMap;
    private final OrthogonalTiledMapRenderer renderer;
    private final Player player;
    private final PlayerInteraction playerInteraction;
    private final OrthographicCamera camera;
    private final CollisionManager collisionManager;
    private final NpcManager npcManager;
    private final PlayerSpawnManager playerSpawnManager;
    private final InteractableManager interactableManager;
    private StatsUI statsUI;


    private String notificationText = "";
    private float notificationTime = 0f;   // seconds left to show
    private final float NOTIFICATION_DURATION = 15f; // show for x seconds
    private BitmapFont font; // create in constructor

    private boolean isRobberyActive = false;
    private float robberyTimeTotal = 0f;
    private float robberyTimeLeft = 0f;
    private GameScreen previousGameScreen;

    private boolean inventoryOpen = false;
    private float stateTime = 0f;

    private Array<Bullet> bullets;

    private boolean paused = false;
    private PauseMenu pauseMenu;

    private final boolean loadFromSave;

    public GameScreen(Game game, TiledMap tiledMap) {
        this(game, tiledMap, false);
    }

    public GameScreen(Game game, TiledMap tiledMap, boolean loadFromSave) {
        this.game = game;
        this.tiledMap = tiledMap;
        this.loadFromSave = loadFromSave;
        this.font = FontGenerator.getFont();
        font.getData().setScale(1.5f);
        font.setColor(Color.RED);


        this.spriteBatch = new SpriteBatch();
        this.renderer = new OrthogonalTiledMapRenderer(tiledMap);

        this.interactableManager = new InteractableManager(tiledMap);
        this.npcManager = new NpcManager(tiledMap);
        this.playerSpawnManager = new PlayerSpawnManager(tiledMap);
        this.collisionManager = new CollisionManager(tiledMap);
        this.playerInteraction = new PlayerInteraction(interactableManager.getInteractables());

        this.bullets = new Array<>();
        UIUtilities.changeSpriteBatch(spriteBatch);

        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(1280, 960, camera);
        this.camera.position.set(0, 0, 0);
        this.camera.zoom = 1f;
        camera.update();

        this.player = new Player(new Vector2(playerSpawnManager.getPlayerSpawnPosition()), this, collisionManager);
        collisionManager.addDynamicCollidable(player);
        this.statsUI = new StatsUI(camera, player.getStats());

        if (loadFromSave && SaveManager.hasSave()) {
            SaveManager.applyToPlayer(this.player);
            player.updateStats();

        }

        for (Npc npc : npcManager.getNpcs().values()) {
            collisionManager.addDynamicCollidable(npc);
            interactableManager.addInteractable(npc);
        }
    }

    @Override
    public void show() {
        SoundManager.stopAll();
        SoundManager.play("adventure_soundtrack");

        DialogueSystem.close();
        DialogueSystem.setOnClose(null);

        UIUtilities.init(spriteBatch);

        UIUtilities.setPlayerInventory(player.getInventory());

        UIUtilities.setOnItemDroppedCallback((item, playerPosition) -> {
            Rectangle dropRect = new Rectangle(
                playerPosition.x - 15,
                playerPosition.y - 15,
                30,
                30
            );

            LootNode droppedLoot = new LootNode(dropRect, item);
            interactableManager.addInteractable(droppedLoot);

            System.out.println("Item dropped on ground: " + item.getName());
        });

        pauseMenu = new PauseMenu((FinalProject.Main) game, camera);
        paused = false;
        FinalProject.Main main = (FinalProject.Main) game;

        if (main.showTutorialOnStart) {
            main.showTutorialOnStart = false;

            SettingsScreen settings = new SettingsScreen(main, this);
            settings.forceHowToPlayTab();

            game.setScreen(settings);
            return;
        }

        System.out.println("GameScreen shown");
    }

    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }

        if (!paused) {
            update(delta);
        }



        ScreenUtils.clear(Color.BLACK);
        camera.update();
        renderer.setView(camera);
        renderer.render();

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        draw();
        spriteBatch.end();

        if (paused) {
            boolean closeRequested = pauseMenu.render();
            if (closeRequested) {
                paused = false;
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    // AUTO-SAVE
    @Override
    public void pause() {
        SaveManager.save(this.player);
        PlayerStatsIO.save(this.player.getStats());
    }

    @Override
    public void resume() {}

    // AUTO-SAVE
    @Override
    public void hide() {
        SaveManager.save(this.player);
        PlayerStatsIO.save(this.player.getStats());
    }

    public void update(float delta) {

        stateTime += delta;
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            statsUI.toggle();
        }


        player.update(delta);
        npcManager.update(delta);
        DialogueSystem.update(delta);
        LockPickSystem.update(delta);
        LootSearchSystem.update(delta);
        ShopSystem.update(delta);

        // Update player interaction to prompt interact if possible.
        playerInteraction.update(player);

        for (Bullet bullet : bullets) bullet.update(delta);

        if (UserInputs.isInventoryTogglePressed()) {
            player.getInventoryUI().toggle();
        }

        if (player.isMoving()) {
            DialogueSystem.close();
            LockPickSystem.close();
            LootSearchSystem.close();
            ShopSystem.close();
            player.getInventoryUI().close();
        }

        if (UserInputs.isInteractPressed()) playerInteraction.interact(player);

        if (player.getInventoryUI().isVisible()) {
            UIUtilities.handleInventorySelection(player.getPosition());
        }

        if (isRobberyActive){
            robberyTimeLeft -= delta;
            if (robberyTimeLeft <= 0) {
                robberyTimeLeft = 0;
                isRobberyActive = false;
                onRobberyTimeExpired();
            }
        }

        // Update notification
        if (notificationTime > 0) {
            notificationTime -= delta;
            if (notificationTime < 0) notificationTime = 0;
        }
    }

    public void draw() {
        for (Interactable interactable : interactableManager.getInteractables())
            interactable.draw(spriteBatch);
        npcManager.draw(spriteBatch);
        player.draw(spriteBatch);
        playerInteraction.draw(spriteBatch);
        LockPickSystem.draw(spriteBatch);
        DialogueSystem.draw(spriteBatch);
        LootSearchSystem.draw(spriteBatch);
        UIUtilities.drawTextNotification(spriteBatch);
        statsUI.draw(spriteBatch);

        //collisionManager.draw(spriteBatch); // Testing purposes only



        ShopSystem.draw(spriteBatch);

        for (Bullet bullet : bullets)
            bullet.draw(spriteBatch);

        if (player.getInventoryUI().isVisible()) {
            UIUtilities.drawInventoryUI(spriteBatch);
        }

        if (isRobberyActive()){
            UIUtilities.drawRobberyTimeBar(spriteBatch, calculateRobberyTimeProgress());
        }

        UIUtilities.drawTextNotification(spriteBatch);
    }

    @Override
    public void dispose() {
        spriteBatch.dispose();
        player.getInventoryUI().dispose();
        LootSearchSystem.dispose();
        UIUtilities.dispose();


        PlayerStatsIO.save(this.player.getStats());
        SaveManager.save(this.player);
    }

    public void startRobberyTimer(float seconds){
        this.robberyTimeTotal = seconds;
        this.robberyTimeLeft = seconds;
        this.isRobberyActive = true;
    }

    public float calculateRobberyTimeProgress(){
        return this.robberyTimeLeft/this.robberyTimeTotal;
    }

    public void cancelRobbery(){
        this.isRobberyActive = false;
        this.robberyTimeLeft = 0;
    }

    public void onRobberyTimeExpired(){
        notificationText =
            "Time's up! Your inventory has been cleared! \n" +
                "You failed to leave the house before the\n" +
                " timer ran out.";
        notificationTime = NOTIFICATION_DURATION;
        UIUtilities.setTextNotification(notificationText, notificationTime);

        // Clear inventory
        player.getInventory().clear();
        resetPlayerSpawn();

        backToWorld();
    }

    public TiledMap getMap() {
        return this.tiledMap;
    }

    public boolean isRobberyActive() {
        return this.isRobberyActive;
    }

    public float getRobberyTimeLeft() {
        return this.robberyTimeLeft;
    }

    public SpriteBatch getSpriteBatch() {
        return this.spriteBatch;
    }

    public void setPreviousGameScreen(GameScreen gameScreen) {
        this.previousGameScreen = gameScreen;
    }

    public void changeMap(TiledMap tiledMap, GameScreen prevGameScreen) {
        GameScreen gameScreen = new GameScreen(this.game, tiledMap);
        gameScreen.setPreviousGameScreen(prevGameScreen);
        game.setScreen(gameScreen);
    }

    public void backToWorld() {
        if (previousGameScreen != null) {
            game.setScreen(previousGameScreen);
        } else {
            System.out.println("No previous game screen found. Going to the main main");
        }
    }

    public void backToWorld(String notificationText, float notificationTime) {
        if (previousGameScreen != null) {
            game.setScreen(previousGameScreen);
        } else {
            System.out.println("No previous game screen found. Going to the main main");
        }
    }

    public void resetPlayerSpawn(){
        this.player.setPosition(playerSpawnManager.getPlayerSpawnPosition());
    }

    public void setGameScreen(GameScreen gameScreen) {
        gameScreen.setPreviousGameScreen(this);
        game.setScreen(gameScreen);
    }

    public Game getGame() { return this.game; }
}
