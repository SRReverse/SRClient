package mobi.sr.game.ui;

import androidx.core.view.InputDeviceCompat;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import com.badlogic.gdx.utils.Pool;

/* JADX INFO: loaded from: classes3.dex */
public final class UIUtils {
    public static final Color COLOR_TRANSPARENT_100 = new Color(InputDeviceCompat.SOURCE_ANY);
    public static final Color COLOR_TRANSPARENT_075 = new Color(-192);
    public static final Color COLOR_TRANSPARENT_050 = new Color(-128);
    public static final Color COLOR_TRANSPARENT_025 = new Color(-64);
    public static final Color COLOR_TRANSPARENT_000 = new Color(-1);

    public interface ChangeListener<T> {
        void onChanged(T t);
    }

    public interface Playable {
        void play();
    }

    private UIUtils() {
    }

    public static abstract class RunAction extends Action implements Runnable {
        private boolean ran;

        public abstract void run();

        @Override // com.badlogic.gdx.scenes.scene2d.Action
        public boolean act(float delta) {
            if (!this.ran) {
                this.ran = true;
                Pool<?> pool = getPool();
                setPool(null);
                try {
                    run();
                } finally {
                    setPool(pool);
                }
            }
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Action
        public void restart() {
            this.ran = false;
        }
    }

    public static class PlayAction extends RunAction {
        public static PlayAction newAction() {
            return (PlayAction) Actions.action(PlayAction.class);
        }

        @Override // mobi.sr.game.ui.UIUtils.RunAction, java.lang.Runnable
        public void run() {
            if (getActor() instanceof Playable) {
                ((Playable) getActor()).play();
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static void validateChildren(Group group) {
        if (group instanceof Layout) {
            ((Layout) group).validate();
        }
        for (Object obj : group.getChildren()) {
            if (obj instanceof Group) {
                validateChildren((Group) obj);
            } else if (obj instanceof Layout) {
                ((Layout) obj).validate();
            }
        }
    }
}
