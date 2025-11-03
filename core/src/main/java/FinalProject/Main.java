package FinalProject;

import FinalProject.Screens.GameScreen;
import FinalProject.Screens.LoadingScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;

import java.util.Stack;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    private Stack<Screen> screenStack;
	private GameScreen gameScreen;  // Go to screen
    private LoadingScreen loadingScreen;

    @Override
    public void create() {
        screenStack = new Stack<Screen>();

        gameScreen = new GameScreen();
        loadingScreen = new LoadingScreen(this);

        screenStack.push(gameScreen);
        screenStack.push(loadingScreen);
        setScreen(screenStack.peek());
	}
}


