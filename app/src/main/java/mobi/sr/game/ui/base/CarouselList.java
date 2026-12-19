package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.DelegateAction;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.ui.utils.OneTouchListener;

/* JADX INFO: loaded from: classes3.dex */
public class CarouselList extends Container {
    private final Array<CarouselContainer> widgets = new Array<>();
    private float centerX = 0.0f;
    private float centerY = 0.0f;
    private float padding = 0.0f;
    private float maxY = 0.0f;
    private int activeIndex = -1;
    private Rectangle cullingArea = new Rectangle();
    private Action scrollToAction = null;
    private ActorGestureListener listener = new ActorGestureListener() { // from class: mobi.sr.game.ui.base.CarouselList.1
        private boolean fling = false;

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener
        public void touchDown(InputEvent event, float x, float y, int pointer, int button) {
            if (!CarouselList.this.isEmpty()) {
                CarouselList.this.clearActions();
                this.fling = false;
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener
        public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
            if (!CarouselList.this.isEmpty() && !this.fling) {
                CarouselList.this.scrollToNearest();
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener
        public void pan(InputEvent event, float x, float y, float deltaX, float deltaY) {
            if (!CarouselList.this.isEmpty()) {
                if (CarouselList.this.getStage() != null) {
                    CarouselList.this.getStage().cancelTouchFocusExcept(CarouselList.this.listener, CarouselList.this);
                }
                float deltaY2 = Math.min(deltaY, 64.0f);
                CarouselList.this.centerY = MathUtils.clamp(CarouselList.this.centerY + deltaY2, 0.0f, CarouselList.this.maxY);
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener
        public void fling(InputEvent event, float velocityX, float velocityY, int button) {
            if (!CarouselList.this.isEmpty()) {
                float absVelocityY = Math.abs(velocityY);
                if (absVelocityY > 150.0f) {
                    int dindex = Math.round(absVelocityY / CarouselList.this.getHeight());
                    this.fling = true;
                    int dindex2 = MathUtils.clamp(dindex, 2, 24);
                    if (velocityY < 0.0f) {
                        dindex2 = -dindex2;
                    }
                    int newIndex = MathUtils.clamp(CarouselList.this.findNearest() + dindex2, 0, CarouselList.this.widgets.size - 1);
                    CarouselList.this.scrollTo(newIndex, 2.0f);
                }
            }
        }
    };

    public CarouselList() {
        addCaptureListener(this.listener);
    }

    void test() {
        setPadding(0.0f);
        for (int i = 0; i < 32; i++) {
            final SRTextButton image = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, "Button #" + i);
            image.setFillParent(true);
            Container container = new Container() { // from class: mobi.sr.game.ui.base.CarouselList.2
                @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
                public float getPrefWidth() {
                    return image.getPrefWidth() * 2.0f;
                }

                @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
                public float getPrefHeight() {
                    return image.getPrefHeight() * 2.0f;
                }
            };
            container.addActor(image);
            container.pack();
            addWidget(container);
        }
    }

    private void computeMaxY() {
        if (this.widgets.size == 0) {
            this.maxY = 0.0f;
            return;
        }
        float fullHeight = 0.0f;
        for (int i = 0; i < this.widgets.size; i++) {
            fullHeight += this.widgets.get(i).getPrefHeight();
        }
        this.maxY = ((fullHeight + (this.padding * (this.widgets.size - 1))) - (this.widgets.first().getPrefHeight() * 0.5f)) - (this.widgets.peek().getPrefHeight() * 0.5f);
        this.centerX = MathUtils.clamp(this.centerX, 0.0f, this.maxY);
    }

    public void addWidget(Container widget) {
        if (this.scrollToAction != null) {
            removeAction(this.scrollToAction);
            this.scrollToAction = null;
            scrollToNearest();
        }
        if (widget == null) {
            throw new IllegalArgumentException("widget cannot be null");
        }
        CarouselContainer container = new CarouselContainer(widget);
        container.setIndex(this.widgets.size);
        this.widgets.add(container);
        addActor(container);
        computeMaxY();
        if (this.widgets.size == 1) {
            setActive(0);
        }
    }

    public float indexToCoords(int index) {
        if (this.widgets.size == 0) {
            throw new IllegalStateException();
        }
        if (index < 0 && index >= this.widgets.size) {
            throw new IllegalArgumentException();
        }
        float coordY = 0.0f;
        for (int i = 0; i < index; i++) {
            coordY += this.widgets.get(i).getPrefHeight();
        }
        return coordY + (index * this.padding);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.cullingArea.x = 0.0f;
        this.cullingArea.y = 0.0f;
        this.cullingArea.width = getWidth();
        this.cullingArea.height = getHeight();
        setCullingArea(this.cullingArea);
    }

    public CarouselContainer getActiveWidget() {
        if (this.activeIndex == -1) {
            return null;
        }
        return this.widgets.get(this.activeIndex);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isEmpty() {
        return this.widgets.size == 0;
    }

    private boolean checkIndex(int index) {
        return index != -1 && index >= 0 && index < this.widgets.size;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int findNearest() {
        if (isEmpty()) {
            return -1;
        }
        float parentCenterY = getHeight() * 0.5f;
        float dy = Math.abs(parentCenterY - this.widgets.get(0).getY(1));
        int index = 0;
        int size = this.widgets.size;
        for (int i = 1; i < size; i++) {
            CarouselContainer widget = this.widgets.get(i);
            float dyi = Math.abs(parentCenterY - widget.getY(1));
            if (dyi < dy) {
                dy = dyi;
                index = i;
            }
        }
        return index;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scrollToNearest() {
        if (!isEmpty()) {
            int index = findNearest();
            setActive(index);
            scrollTo(index, 1.0f);
        }
    }

    public void scrollTo(final int index, float duration) {
        if (this.scrollToAction != null) {
            removeAction(this.scrollToAction);
            this.scrollToAction = null;
        }
        clearActions();
        if (checkIndex(index)) {
            Action action = new TemporalAction(duration, Interpolation.exp10Out) { // from class: mobi.sr.game.ui.base.CarouselList.3
                private final float endY;
                private final float startY;

                {
                    this.startY = CarouselList.this.centerY;
                    this.endY = CarouselList.this.indexToCoords(index);
                }

                @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
                protected void update(float percent) {
                    CarouselList.this.centerY = this.startY + ((this.endY - this.startY) * percent);
                }
            };
            this.scrollToAction = Actions.parallel(action, new DelegateAction() { // from class: mobi.sr.game.ui.base.CarouselList.4
                @Override // com.badlogic.gdx.scenes.scene2d.actions.DelegateAction
                protected boolean delegate(float delta) {
                    if (CarouselList.this.widgets.size > index) {
                        float parentCenterY = CarouselList.this.getHeight() * 0.5f;
                        CarouselContainer widget = (CarouselContainer) CarouselList.this.widgets.get(index);
                        float centerY = widget.getY(1);
                        if (Math.abs(parentCenterY - centerY) < widget.getHeight() * 0.5f) {
                            CarouselList.this.setActive(index);
                            CarouselList.this.scrollToAction = null;
                            return true;
                        }
                    }
                    return false;
                }
            });
            addAction(this.scrollToAction);
        }
    }

    private void updateWidgets() {
        float prefHeight;
        float height;
        if (this.widgets.size != 0) {
            float parentCenterX = getWidth() * 0.5f;
            float parentCenterY = getHeight() * 0.5f;
            float parentHeight = getHeight();
            if (parentHeight != 8.0f) {
                float nextY = this.centerY;
                int size = this.widgets.size;
                for (int i = 0; i < size; i++) {
                    ScaleContainer<?> widget = this.widgets.get(i);
                    float x = parentCenterX + this.centerX;
                    float y = parentCenterY + nextY;
                    float a = Math.abs(y - parentCenterY) / (0.55f * parentHeight);
                    float scale = MathUtils.clamp(1.0f - (a * a), 0.0f, 1.0f);
                    widget.setSize(widget.getPrefWidth() * scale, widget.getPrefHeight() * scale);
                    if (y > parentCenterY) {
                        prefHeight = widget.getHeight();
                        height = widget.getPrefHeight();
                    } else {
                        prefHeight = widget.getPrefHeight();
                        height = widget.getHeight();
                    }
                    float localOffsetY = prefHeight - height;
                    widget.setPosition(x, (0.5f * localOffsetY) + y, 1);
                    widget.setAlpha(scale);
                    nextY -= widget.getPrefHeight() + this.padding;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setActive(int index) {
        if (this.activeIndex != index && checkIndex(index)) {
            if (this.activeIndex != -1) {
                this.widgets.get(this.activeIndex).setActive(false);
            }
            this.activeIndex = index;
            if (this.activeIndex != -1) {
                this.widgets.get(this.activeIndex).setActive(true);
            }
        }
    }

    public void clearWidgets() {
        if (this.scrollToAction != null) {
            removeAction(this.scrollToAction);
            this.scrollToAction = null;
        }
        int size = this.widgets.size;
        for (int i = 0; i < size; i++) {
            removeActor(this.widgets.get(i));
        }
        this.widgets.clear();
        this.centerX = 0.0f;
        this.centerY = 0.0f;
        this.activeIndex = -1;
        this.maxY = 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        updateWidgets();
        boolean cliped = clipBegin();
        try {
            super.draw(batch, parentAlpha);
        } finally {
            if (cliped) {
                clipEnd();
            }
        }
    }

    public float getPadding() {
        return this.padding;
    }

    public void setPadding(float padding) {
        this.padding = padding;
    }

    public class CarouselContainer extends ScaleContainer<Container> {
        private boolean active;
        private int index;

        public CarouselContainer(Container widget) {
            super(widget);
            widget.setTouchable(Touchable.disabled);
            this.active = false;
            addListener(new OneTouchListener() { // from class: mobi.sr.game.ui.base.CarouselList.CarouselContainer.1
                private boolean dragged = false;

                @Override // mobi.sr.game.ui.utils.OneTouchListener
                public boolean touchDown(InputEvent event, float x, float y, int button) {
                    if (CarouselContainer.this.isActive()) {
                        return false;
                    }
                    this.dragged = false;
                    return true;
                }

                @Override // mobi.sr.game.ui.utils.OneTouchListener
                public void touchDragged(InputEvent event, float x, float y) {
                    this.dragged = true;
                }

                @Override // mobi.sr.game.ui.utils.OneTouchListener
                public void touchUp(InputEvent event, float x, float y, int button) {
                    if (!this.dragged) {
                        CarouselList.this.scrollTo(CarouselContainer.this.index, 0.75f);
                    }
                }
            });
        }

        public boolean isActive() {
            return this.active;
        }

        public void setActive(boolean active) {
            this.active = active;
            getWidget().setTouchable(active ? Touchable.enabled : Touchable.disabled);
        }

        public int getIndex() {
            return this.index;
        }

        public void setIndex(int index) {
            this.index = index;
        }
    }
}
