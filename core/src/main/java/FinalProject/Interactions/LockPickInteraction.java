package FinalProject.Interactions;

import FinalProject.Interactables.Pickable.Pickable;
import FinalProject.Managers.SoundManager;
import FinalProject.Managers.TextureManager;
import FinalProject.Player.Player;
import FinalProject.UIUtilities;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

public final class LockPickInteraction {
    private Player player;
    private Pickable pickable;
    private float lockDifficulty;
    private float progress;
    private final float progressMultiplier;
    private float progressPercentage;
    private float timer;

    private static LockPickInteraction active;

    public static void start(Player player, Pickable pickable) {
        if (active != null) { return; }
        active = new LockPickInteraction(player, pickable);

        SoundManager.play("lock_picking");
    }

    public static void close(){
        SoundManager.stop("lock_picking");
        active = null;
    }

    public static void draw(SpriteBatch spriteBatch) {
        if (active == null) return;

        UIUtilities.drawPlayerProgressBar(spriteBatch, TextureManager.get("UI-561"), TextureManager.get("UI-575"), active.player.getPosition(), active.progressPercentage);
    }

    public static void update(float delta) {
        if (active == null) return;

        active.timer += delta;

        // Example: every 1 second, increase progress a bit
        if (active.timer >= 1f) {
            // Reset the timer
            active.timer = 0f;

            active.progress += MathUtils.random(0.2f, 0.5f) * active.progressMultiplier;
            active.progressPercentage = MathUtils.clamp(active.progress / active.lockDifficulty, 0f, 1f);
        }

        if (active.progress >= active.lockDifficulty) {
            finish();
        }
    }

    private static void finish() {
        SoundManager.stop("lock_picking");
        active.pickable.unlock();
        System.out.println("Lock picked!");

        active = null;
    }

    public static boolean isActive() { return active != null; }

    private LockPickInteraction(Player player, Pickable pickable) {
        this.player = player;
        this.pickable = pickable;
        this.lockDifficulty = pickable.getLockLevel();

        timer = 0f;
        progress = 0f;
        progressMultiplier =  player.getStats().getDexterity() / 10 + 1;
    }
}

