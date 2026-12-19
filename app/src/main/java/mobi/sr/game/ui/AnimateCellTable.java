package mobi.sr.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.SnapshotArray;
import mobi.sr.game.ui.base.Container;

/* JADX INFO: loaded from: classes3.dex */
public class AnimateCellTable extends Container {
    private static final float DURATION = 0.25f;
    private static final String TAG = AnimateCellTable.class.getSimpleName();
    private AnimateCellTableGrow grow = AnimateCellTableGrow.BOTTOM;
    private float pad = 0.0f;
    private float prefWidth = 0.0f;
    private float prefHeight = 0.0f;

    public enum AnimateCellTableGrow {
        RIGHT,
        BOTTOM
    }

    public void clearChildrenActions() {
        Array<Action> actions = getActions();
        if (actions.size > 0) {
            int i = 0;
            while (i < actions.size) {
                Action action = actions.get(i);
                Actor target = action.getTarget();
                if (target != this && (target.getParent() == this || target.getParent() == null || target.getStage() == null)) {
                    action.setActor(null);
                    actions.removeIndex(i);
                    i--;
                }
                i++;
            }
        }
    }

    public void removeChildrenActions(Actor actor) {
        Array<Action> actions = getActions();
        if (actions.size > 0) {
            int i = 0;
            while (i < actions.size) {
                Action action = actions.get(i);
                if (action.getTarget() != this && action.getTarget() == actor) {
                    action.setActor(null);
                    actions.removeIndex(i);
                    i--;
                }
                i++;
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void composition(boolean animate) {
        int columns;
        Gdx.app.debug(TAG, "composition with: " + animate);
        clearChildrenActions();
        float width = getWidth();
        float height = getHeight();
        if (width != 0.0f || height != 0.0f) {
            SnapshotArray<Actor> children = getChildren();
            if (children.size != 0) {
                float maxActorWidth = 0.0f;
                float maxActorHeight = 0.0f;
                int count = 0;
                int size = children.size;
                for (int i = 0; i < size; i++) {
                    Actor actor = children.get(i);
                    if (actor instanceof Layout) {
                        Layout layout = (Layout) actor;
                        layout.pack();
                    }
                    float actorWidth = actor.getWidth();
                    float actorHeight = actor.getHeight();
                    if (actorWidth > 0.0f && actorHeight > 0.0f) {
                        count++;
                    }
                    if (actorWidth > maxActorWidth) {
                        maxActorWidth = actorWidth;
                    }
                    if (actorHeight > maxActorHeight) {
                        maxActorHeight = actorHeight;
                    }
                }
                float maxActorWidth2 = maxActorWidth + (this.pad * 2.0f);
                float maxActorHeight2 = maxActorHeight + (this.pad * 2.0f);
                if (maxActorWidth2 != 0.0f && maxActorHeight2 != 0.0f && (columns = MathUtils.floor(width / maxActorWidth2)) != 0) {
                    int rows = (count / columns) + (count % columns > 0 ? 1 : 0);
                    float oldPrefWidth = this.prefWidth;
                    float oldPrefHeight = this.prefHeight;
                    this.prefWidth = columns * maxActorWidth2;
                    this.prefHeight = rows * maxActorHeight2;
                    if (this.prefWidth != oldPrefWidth || this.prefHeight != oldPrefHeight) {
                        invalidateHierarchy();
                    }
                    float maxActorWidth3 = maxActorWidth2 + ((width - this.prefWidth) / columns);
                    float parentHeight = this.prefHeight;
                    float offsetY = parentHeight - oldPrefHeight;
                    int number = 0;
                    int size2 = children.size;
                    for (int i2 = 0; i2 < size2; i2++) {
                        Actor actor2 = children.get(i2);
                        actor2.moveBy(0.0f, offsetY);
                        float actorWidth2 = actor2.getWidth();
                        float actorHeight2 = actor2.getHeight();
                        if (actorWidth2 > 0.0f && actorHeight2 > 0.0f) {
                            int column = number % columns;
                            int row = number / columns;
                            float targetCenterX = (column * maxActorWidth3) + (0.5f * maxActorWidth3);
                            float targetCenterY = (parentHeight - (row * maxActorHeight2)) - (0.5f * maxActorHeight2);
                            float targetActorX = targetCenterX - (actor2.getWidth() * 0.5f);
                            float targetActorY = targetCenterY - (actor2.getHeight() * 0.5f);
                            if (animate) {
                                float k = 0.25f * ((number + 1.0f) / count);
                                MoveToAction action = Actions.moveTo(targetActorX, targetActorY, 0.25f + k, Interpolation.exp10);
                                action.setTarget(actor2);
                                addAction(action);
                            } else {
                                actor2.setPosition(targetActorX, targetActorY);
                            }
                            number++;
                        }
                    }
                }
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        composition(true);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void invalidate() {
        super.invalidate();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group
    public void clearChildren() {
        clearChildrenActions();
        super.clearChildren();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group
    public final boolean removeActor(Actor actor) {
        return removeActor(actor, true);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group
    public boolean removeActor(Actor actor, boolean unfocus) {
        boolean result = super.removeActor(actor, unfocus);
        if (result) {
            removeChildrenActions(actor);
        }
        return result;
    }

    public float getPad() {
        return this.pad;
    }

    public void setPad(float pad) {
        this.pad = pad;
    }

    private AnimateCellTableGrow getGrow() {
        return this.grow;
    }

    private void setGrow(AnimateCellTableGrow grow) {
        if (grow == null) {
            throw new IllegalArgumentException("grow cannot be null");
        }
        this.grow = grow;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.prefWidth;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.prefHeight;
    }
}
