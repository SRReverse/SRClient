package mobi.sr.game.ui.help;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Timer;
import mobi.sr.game.ui.base.Popup;

/* JADX INFO: loaded from: classes3.dex */
public class HelpManager implements Disposable {
    public static final float HELP_DELAY = 0.5f;
    private HelpConfig config;
    private Popup helpPopup;
    private Stage stage;
    private Timer.Task showTask = new Timer.Task() { // from class: mobi.sr.game.ui.help.HelpManager.1
        @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
        public void run() {
            HelpManager.this.showHelp(HelpManager.this.config);
        }
    };
    private DataProvider dataProvider = new ResourceHelpDataProvider();
    private EventListener captureListener = new InputListener() { // from class: mobi.sr.game.ui.help.HelpManager.2
        @Override // com.badlogic.gdx.scenes.scene2d.InputListener
        public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
            return pointer < 1 ? HelpManager.this.handleTouchDown(event) : super.touchDown(event, x, y, pointer, button);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.InputListener
        public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
            if (pointer < 1) {
                HelpManager.this.handleTouchUp();
            }
            super.touchUp(event, x, y, pointer, button);
        }
    };

    public interface DataProvider {
        HelpData get(HelpConfig helpConfig);
    }

    public void bind(Stage stage) {
        if (this.stage != stage) {
            if (this.stage != null) {
                this.stage.removeCaptureListener(this.captureListener);
            }
            this.stage = stage;
            this.stage.addCaptureListener(this.captureListener);
        }
    }

    public void showHelp(HelpConfig config) {
        validateState();
        if (config == null) {
            throw new IllegalArgumentException("The help config must be not null");
        }
        HelpWidget widget = buildHelp(config);
        this.helpPopup = Popup.from(widget).anchor(config.actor).show();
    }

    public void hideHelp() {
        validateState();
        if (this.helpPopup != null) {
            this.helpPopup.hide().dispose();
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.stage != null) {
            this.stage = null;
        }
    }

    public DataProvider getDataProvider() {
        return this.dataProvider;
    }

    private void validateState() {
        if (this.stage == null) {
            throw new IllegalStateException("The manager must be bound to the stage before usage");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean handleTouchDown(InputEvent event) {
        HelpTarget target = findTarget(event.getTarget());
        if (target != null && target.getHelpConfig() != null && !this.showTask.isScheduled()) {
            this.config = target.getHelpConfig();
            if (this.config.delay > 0.0f) {
                Timer.schedule(this.showTask, this.config.delay);
            } else {
                this.showTask.run();
            }
            return true;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTouchUp() {
        this.showTask.cancel();
        hideHelp();
    }

    private HelpTarget findTarget(Actor from) {
        Actor actor = from;
        while (!(actor instanceof HelpTarget)) {
            actor = actor.getParent();
            if (actor == null) {
                return null;
            }
        }
        return (HelpTarget) actor;
    }

    private HelpWidget buildHelp(HelpConfig config) {
        HelpWidget widget = new HelpWidget();
        HelpData data = this.dataProvider.get(config);
        widget.setTitle(data.getTitle());
        widget.setDesc(data.getText());
        widget.pack();
        return widget;
    }
}
