package FinalProject;

import FinalProject.Interactables.Door;
import FinalProject.Interactables.Pickable;
import FinalProject.Managers.SoundManager;
import FinalProject.Player.Player;
import com.badlogic.gdx.math.MathUtils;

public class LockPickInteraction {
    private final Pickable pickable;
    private float progress = 0;
    private float progressMultiplier = 0;
    private float timer = 0f;
    private boolean isActive = false;

    public LockPickInteraction(Pickable pickable) {
        this.pickable = pickable;
    }

    public void reset() {
        progress = 0f;
        timer = 0f;
        isActive = false;
    }

    public void start(float dexterity) {
        isActive = true;
        SoundManager.play("lock_picking");
        progress = 0f;
        progressMultiplier =  dexterity / 10 + 1;
        timer = 0f;
    }

    public void update(float delta) {
        if (!isActive) return;

        timer += delta;

        // Example: every 1 second, increase progress a bit
        if (timer >= 1f) {
            progress += MathUtils.random(0.2f, 0.5f) * progressMultiplier;
            timer = 0f;
        }

        if (progress >= pickable.getLockLevel()) {
            finish();
        }
    }

    private void finish() {
        isActive = false;
        SoundManager.stop("lock_picking");
        SoundManager.play("unlocked_door");
        System.out.println("Lock picked!");
    }

    public boolean isActive() { return isActive; }
    public float getProgress() { return MathUtils.clamp(progress / pickable.getLockLevel(), 0f, 1f); }
}

