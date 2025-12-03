package FinalProject;

import FinalProject.Screens.GameScreen;
import FinalProject.Screens.LoadingScreen;
import FinalProject.Screens.MainScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import FinalProject.Managers.SaveManager;

public class Main extends Game {
    private LoadingScreen loadingScreen;
    private GameScreen gameScreen;
    private MainScreen mainMenuScreen;
    public boolean showTutorialOnStart = false;



    @Override
    public void create() {

        this.loadingScreen = new LoadingScreen(this);
        this.setScreen(this.loadingScreen);
    }

    @Override
    public void dispose() {
        super.dispose(); // clean up resources
    }

    public void showMainScreen() {
        if (this.mainMenuScreen == null) {
            this.mainMenuScreen = new MainScreen(this);
        }
        this.setScreen(this.mainMenuScreen);
    }

    public void showLoadingScreen() {
        if (this.loadingScreen == null) {
            this.loadingScreen = new LoadingScreen(this);
        }
        this.setScreen(this.loadingScreen);
    }


    public void showGameScreen() {
        if (this.gameScreen == null) {
            this.gameScreen = new GameScreen(
                this,
                (new TmxMapLoader()).load("TiledMaps/rural.tmx")
            );
        }
        this.setScreen(this.gameScreen);
    }


    public void startNewGame() {
        showTutorialOnStart = true;

        this.gameScreen = new GameScreen(
            this,
            (new TmxMapLoader()).load("TiledMaps/rural.tmx")
        );
        this.setScreen(this.gameScreen);
    }


    public void showLoadedGameScreen() {

        String worldName = SaveManager.getSavedWorldNameOrDefault();

        this.gameScreen = new GameScreen(
            this,
            (new TmxMapLoader()).load("TiledMaps/" + worldName + ".tmx"),
            true
        );
        this.setScreen(this.gameScreen);
    }

    public void returnToMenuScreen() {
        // Placeholder for future return to menu logic
    }
}
