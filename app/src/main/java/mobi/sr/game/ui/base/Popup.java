package mobi.sr.game.ui.base;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.SequenceAction;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class Popup implements Disposable {
    public static final float MIN_DISTANCE = 20.0f;
    private Actor actor;
    private Actor anchor;
    private boolean autoClose;
    private Stage stage;
    public static float LONG_DURATION = 4.0f;
    public static float SHORT_DURATION = 2.0f;
    public final Action DEFAULT_SHOW_ACTION = Actions.alpha(1.0f, 0.1f, Interpolation.exp5);
    public final Action DEFAULT_HIDE_ACTION = Actions.sequence(Actions.alpha(0.0f, 0.25f, Interpolation.exp5), Actions.removeActor());
    private float duration = SHORT_DURATION;
    private float minDistance = 20.0f;
    private Action showAction = this.DEFAULT_SHOW_ACTION;
    private Action hideAction = this.DEFAULT_HIDE_ACTION;
    private boolean showed = false;
    private boolean needDispose = false;

    private Popup(Actor actor) {
        this.actor = actor;
        actor.getColor().a = 0.0f;
        this.stage = SRGame.getInstance().getScreen().getStage();
    }

    public static Popup from(Actor actor) {
        return new Popup(actor);
    }

    public Popup with(Stage stage) {
        this.stage = stage;
        return this;
    }

    public Popup anchor(Actor anchor) {
        this.anchor = anchor;
        return this;
    }

    public Popup duration(float duration) {
        this.duration = duration;
        return this;
    }

    public Popup minDistance(float distance) {
        this.minDistance = distance;
        return this;
    }

    public Popup autoClose() {
        return autoClose(true);
    }

    public Popup autoClose(boolean auto) {
        this.autoClose = auto;
        return this;
    }

    public Popup showAction(Action action) {
        if (action == null) {
            action = this.DEFAULT_SHOW_ACTION;
        }
        this.showAction = action;
        return this;
    }

    public Popup hideAction(Action action) {
        if (action == null) {
            action = this.DEFAULT_HIDE_ACTION;
        }
        this.hideAction = action;
        return this;
    }

    public Popup show() {
        return show(0.0f, 0.0f, this.anchor, false);
    }

    public Popup show(float x, float y) {
        return show(x, y, null, false);
    }

    public Popup showExactly(float x, float y) {
        return show(x, y, null, true);
    }

    public Popup hide() {
        if (this.showed) {
            this.actor.clearActions();
            this.actor.addAction(this.hideAction);
            this.actor.remove();
            this.showed = false;
            if (this.needDispose) {
                dispose();
            }
        }
        return this;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.showed) {
            this.needDispose = true;
        } else {
            this.actor = null;
            this.stage = null;
        }
    }

    public Actor getActor() {
        return this.actor;
    }

    private Popup show(float x, float y, Actor target, boolean exactly) {
        if (!this.showed && this.actor != null) {
            this.actor.clearActions();
            SequenceAction result = Actions.sequence(this.showAction);
            if (this.autoClose) {
                result.addAction(Actions.delay(this.duration));
                result.addAction(Actions.run(new Runnable() { // from class: mobi.sr.game.ui.base.Popup.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Popup.this.hide();
                    }
                }));
            }
            this.actor.addAction(result);
            boolean fakeTarget = false;
            if (target == null && !exactly) {
                fakeTarget = true;
                target = new Actor();
                target.setPosition(x, y);
                target.setVisible(false);
                this.stage.addActor(target);
            }
            Vector2 pos = exactly ? new Vector2(x, y) : calculatePopupPosition(target);
            if (fakeTarget) {
                target.remove();
            }
            this.actor.setPosition(pos.x, pos.y);
            this.stage.addActor(this.actor);
            this.showed = true;
        }
        return this;
    }

    private Vector2 calculatePopupPosition(Actor target) {
        Vector2 targetPos = new Vector2(target.getX(), target.getY());
        target.getParent().localToStageCoordinates(targetPos);
        float width = this.actor.getWidth();
        float height = this.actor.getHeight();
        float targetWidth = target.getWidth();
        float targetHeight = target.getHeight();
        float bottomY = targetPos.y;
        float leftX = targetPos.x;
        float topY = bottomY + targetHeight;
        float rightX = leftX + targetWidth;
        Vector2 position = new Vector2();
        float fitY = topY + height > this.stage.getHeight() ? this.stage.getHeight() - height : topY;
        if (this.minDistance + topY + height < this.stage.getHeight() && leftX + width < this.stage.getWidth()) {
            position.set(leftX, this.minDistance + topY);
        } else if ((rightX < this.stage.getWidth() / 2.0f || leftX < this.stage.getWidth() / 2.0f) && this.minDistance + rightX + width < this.stage.getWidth()) {
            position.set(this.minDistance + rightX, fitY);
        } else if ((leftX > this.stage.getWidth() / 2.0f || rightX > this.stage.getWidth() / 2.0f) && (leftX - this.minDistance) - width > 0.0f) {
            position.set((leftX - this.minDistance) - width, fitY);
        } else {
            position.set(leftX, fitY);
        }
        return position;
    }
}
