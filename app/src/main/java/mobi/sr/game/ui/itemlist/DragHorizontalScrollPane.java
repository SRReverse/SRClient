package mobi.sr.game.ui.itemlist;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import mobi.sr.game.ui.base.SRScrollPane;

/* JADX INFO: loaded from: classes3.dex */
public class DragHorizontalScrollPane extends SRScrollPane {
    public static final float ANGLE = 45.0f;

    public DragHorizontalScrollPane(Actor widget) {
        super(widget);
        setFlickScroll(true);
        setCancelTouchFocus(false);
        setScrollingDisabled(true, false);
        addListener(new InputListener() { // from class: mobi.sr.game.ui.itemlist.DragHorizontalScrollPane.1
            private int pointer = -1;
            private float touchX = 0.0f;
            private float touchY = 0.0f;
            private final Vector2 vec = new Vector2();
            private boolean tested = false;

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer != -1) {
                    return false;
                }
                this.pointer = pointer;
                this.touchX = x;
                this.touchY = y;
                this.tested = false;
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (this.pointer == pointer && !this.tested) {
                    float offsetX = x - this.touchX;
                    float offsetY = y - this.touchY;
                    this.vec.set(offsetX, offsetY);
                    if (!this.vec.isZero()) {
                        float angle = this.vec.angle();
                        if ((angle >= 135.0f && angle <= 225.0f) || angle <= 45.0f || angle >= 315.0f) {
                            DragHorizontalScrollPane.this.cancel();
                            this.tested = true;
                            return;
                        }
                        float dx = Math.abs(offsetX);
                        float dy = Math.abs(offsetY);
                        float ds = Math.max(dx, dy);
                        if (ds >= 20.0f) {
                            DragHorizontalScrollPane.this.cancelTouchFocus();
                            this.tested = true;
                        }
                    }
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    this.tested = false;
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.base.ScrollPaneFix, com.badlogic.gdx.scenes.scene2d.ui.ScrollPane, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
    }

    public static boolean testHorizontalOnly(Actor actor, InputEvent event, float x, float y) {
        Vector2 oldPos = new Vector2();
        oldPos.x = actor.getX();
        oldPos.y = actor.getY();
        actor.localToStageCoordinates(oldPos);
        Vector2 newPos = new Vector2();
        newPos.x = (event.getStageX() + actor.getX()) - x;
        newPos.y = (event.getStageY() + actor.getY()) - y;
        Vector2 offset = new Vector2();
        offset.set(newPos);
        offset.sub(oldPos);
        if (offset.isZero()) {
            return false;
        }
        float angle = offset.angle();
        return (angle >= 135.0f && angle <= 225.0f) || angle <= 45.0f || angle >= 315.0f;
    }
}
