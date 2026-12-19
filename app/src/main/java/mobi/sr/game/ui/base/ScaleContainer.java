package mobi.sr.game.ui.base;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import com.badlogic.gdx.utils.Scaling;

/* JADX INFO: loaded from: classes3.dex */
public class ScaleContainer<T extends Actor & Layout> extends Container {
    private int align;
    private boolean isFillX;
    private boolean isFillY;
    private float scalePref;
    private Scaling scaling;
    private T widget;

    public ScaleContainer() {
        this(null);
    }

    public ScaleContainer(T widget) {
        this(widget, 1.0f);
    }

    public ScaleContainer(T widget, float scalePref) {
        this.scalePref = scalePref;
        this.scaling = Scaling.fit;
        this.align = 1;
        this.isFillX = false;
        this.isFillY = false;
        setWidget(widget);
    }

    public T getWidget() {
        return this.widget;
    }

    public void setWidget(T widget) {
        if (widget == this) {
            throw new IllegalArgumentException("actor cannot be the Container.");
        }
        if (widget != this.widget) {
            if (this.widget != null) {
                super.removeActor(this.widget);
            }
            this.widget = widget;
            if (widget != null) {
                super.addActor(widget);
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group
    public void addActor(Actor actor) {
        throw new UnsupportedOperationException("Use Container#setWidget.");
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group
    public void addActorAt(int index, Actor actor) {
        throw new UnsupportedOperationException("Use Container#setWidget.");
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group
    public void addActorBefore(Actor actorBefore, Actor actor) {
        throw new UnsupportedOperationException("Use Container#setWidget.");
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group
    public void addActorAfter(Actor actorAfter, Actor actor) {
        throw new UnsupportedOperationException("Use Container#setWidget.");
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group
    public boolean removeActor(Actor actor, boolean unfocus) {
        if (actor != this.widget) {
            return false;
        }
        this.widget = null;
        return super.removeActor(actor, unfocus);
    }

    public float getWidgetPrefWidth() {
        if (this.widget != null) {
            return this.widget.getPrefWidth();
        }
        return 0.0f;
    }

    public float getWidgetPrefHeight() {
        if (this.widget != null) {
            return this.widget.getPrefHeight();
        }
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return getWidgetPrefWidth() * this.scalePref;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return getWidgetPrefHeight() * this.scalePref;
    }

    public float getScalePref() {
        return this.scalePref;
    }

    public void setScalePref(float scalePref) {
        this.scalePref = scalePref;
    }

    public Scaling getScaling() {
        return this.scaling;
    }

    public void setScaling(Scaling scaling) {
        if (scaling == null) {
            scaling = Scaling.none;
        }
        this.scaling = scaling;
    }

    public int getAlign() {
        return this.align;
    }

    public void setAlign(int align) {
        this.align = align;
    }

    public boolean isFillX() {
        return this.isFillX;
    }

    public void setFillX(boolean isFillX) {
        this.isFillX = isFillX;
    }

    public boolean isFillY() {
        return this.isFillY;
    }

    public void setFillY(boolean isFillY) {
        this.isFillY = isFillY;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        if (this.widget != null) {
            float width = getWidth();
            float height = getHeight();
            float prefWidth = this.isFillX ? width : getWidgetPrefWidth();
            float prefHeight = this.isFillY ? height : getWidgetPrefHeight();
            Vector2 scale = this.scaling.apply(prefWidth, prefHeight, width, height);
            float scaleX = scale.x / prefWidth;
            float scaleY = scale.y / prefHeight;
            this.widget.setSize(prefWidth, prefHeight);
            this.widget.setOrigin(1);
            this.widget.setScale(scaleX, scaleY);
            if ((this.align & 8) != 0) {
                this.widget.setX((-(prefWidth - (prefWidth * scaleX))) * 0.5f);
            } else if ((this.align & 16) != 0) {
                this.widget.setX((width - prefWidth) + ((prefWidth - (prefWidth * scaleX)) * 0.5f));
            } else {
                this.widget.setX((width - prefWidth) * 0.5f);
            }
            if ((this.align & 4) != 0) {
                this.widget.setY((-(prefHeight - (prefHeight * scaleY))) * 0.5f);
            } else if ((this.align & 2) != 0) {
                this.widget.setY((height - prefHeight) + ((prefHeight - (prefHeight * scaleY)) * 0.5f));
            } else {
                this.widget.setY((height - prefHeight) * 0.5f);
            }
        }
    }
}
