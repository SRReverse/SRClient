package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import com.badlogic.gdx.utils.Scaling;

/* JADX INFO: loaded from: classes3.dex */
public class DrawActionWidget<T extends Actor & Layout> extends ScaleContainer<T> {
    private DrawActionWidgetListener<T> listener;

    public interface DrawActionWidgetListener<T extends Actor & Layout> {
        void onDraw(DrawActionWidget<T> drawActionWidget);
    }

    private DrawActionWidget() {
        setScaling(Scaling.none);
        setFillX(false);
        setFillY(false);
        setAlign(1);
    }

    public static DrawActionWidget newInstance() {
        DrawActionWidget instance = new DrawActionWidget();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        if (this.listener != null) {
            this.listener.onDraw(this);
        }
    }

    public void setListener(DrawActionWidgetListener<T> listener) {
        this.listener = listener;
    }

    public DrawActionWidgetListener<T> getListener() {
        return this.listener;
    }
}
