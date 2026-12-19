package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;

/* JADX INFO: loaded from: classes3.dex */
public class ScrollPaneFix extends ScrollPane {
    private boolean layoutTest;
    private float oldWidgetHeight;
    private float oldWidgetWidth;

    public ScrollPaneFix(Actor widget) {
        super(widget);
        init();
    }

    private void init() {
        this.oldWidgetWidth = 0.0f;
        this.oldWidgetHeight = 0.0f;
        this.layoutTest = false;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.ScrollPane, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        if (this.layoutTest) {
            this.layoutTest = false;
            float oldScrollX = getScrollX();
            float oldScrollY = getScrollY();
            super.layout();
            Actor widget = getWidget();
            if (this.oldWidgetWidth == widget.getWidth() && this.oldWidgetHeight == widget.getHeight()) {
                scrollX(oldScrollX);
                scrollY(oldScrollY);
                return;
            }
            return;
        }
        super.layout();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void invalidateHierarchy() {
        super.invalidateHierarchy();
        Actor widget = getWidget();
        this.oldWidgetWidth = widget.getWidth();
        this.oldWidgetHeight = widget.getHeight();
        this.layoutTest = true;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.ScrollPane, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void drawDebug(ShapeRenderer shapes) {
        shapes.flush();
        applyTransform(shapes, computeTransform());
        drawDebugChildren(shapes);
        resetTransform(shapes);
    }
}
