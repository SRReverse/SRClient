package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Pools;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class SliderWidget extends Container {
    private Image imageSliderGrip;
    private Image imageSliderLine;
    private float max;
    private float min;
    private float value;

    protected SliderWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.imageSliderLine = new Image();
        this.imageSliderLine.setPatch(atlasCommon.createPatch("slider_line"));
        this.imageSliderLine.setScaling(Scaling.stretch);
        this.imageSliderLine.setFillParent(true);
        addActor(this.imageSliderLine);
        this.imageSliderGrip = new Image();
        this.imageSliderGrip.setRegion(atlasCommon.findRegion("slider_grip"));
        this.imageSliderGrip.pack();
        addActor(this.imageSliderGrip);
        this.min = 0.0f;
        this.max = 1.0f;
        this.value = 0.0f;
        addListeners();
    }

    private void addListeners() {
        this.imageSliderLine.addListener(new ClickListener() { // from class: mobi.sr.game.ui.SliderWidget.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                float t = (x - (SliderWidget.this.imageSliderGrip.getWidth() * 0.5f)) / (SliderWidget.this.imageSliderLine.getWidth() - SliderWidget.this.imageSliderGrip.getWidth());
                SliderWidget.this.setValue(SliderWidget.this.min + ((SliderWidget.this.max - SliderWidget.this.min) * MathUtils.clamp(t, 0.0f, 1.0f)));
            }
        });
        this.imageSliderGrip.addListener(new InputListener() { // from class: mobi.sr.game.ui.SliderWidget.2
            private float touchX;
            private int pointer = -1;
            private Vector2 vector = new Vector2();

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer != -1) {
                    return false;
                }
                this.pointer = pointer;
                this.touchX = x;
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                if (this.pointer == pointer) {
                    Vector2 v = this.vector;
                    v.x = x;
                    v.y = y;
                    SliderWidget.this.imageSliderGrip.localToParentCoordinates(v);
                    v.x -= this.touchX;
                    float t = v.x / (SliderWidget.this.imageSliderLine.getWidth() - SliderWidget.this.imageSliderGrip.getWidth());
                    SliderWidget.this.setValue(SliderWidget.this.min + ((SliderWidget.this.max - SliderWidget.this.min) * MathUtils.clamp(t, 0.0f, 1.0f)));
                }
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                }
            }
        });
    }

    public static SliderWidget newInstance() {
        SliderWidget instance = new SliderWidget();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        updateGrip();
    }

    private void updateGrip() {
        float width = getWidth();
        float height = getHeight();
        this.imageSliderGrip.setX(((width - this.imageSliderGrip.getWidth()) * this.value) / (this.max - this.min));
        this.imageSliderGrip.setY((height - this.imageSliderGrip.getHeight()) * 0.5f);
    }

    public float getMin() {
        return this.min;
    }

    public float getMax() {
        return this.max;
    }

    public float getValue() {
        return this.value;
    }

    public void setInterval(float min, float max) {
        setInterval(min, max, true);
    }

    public void setInterval(float min, float max, boolean notify) {
        if (min >= max) {
            throw new IllegalArgumentException("min >= max");
        }
        this.min = min;
        this.max = max;
        this.value = min;
        updateGrip();
        if (notify) {
            ChangeListener.ChangeEvent event = (ChangeListener.ChangeEvent) Pools.obtain(ChangeListener.ChangeEvent.class);
            if (!fire(event)) {
            }
            Pools.free(event);
        }
    }

    public void setValue(float value) {
        setValue(value, true);
    }

    public void setValue(float value, boolean notify) {
        this.value = MathUtils.clamp(value, this.min, this.max);
        updateGrip();
        if (notify) {
            ChangeListener.ChangeEvent event = (ChangeListener.ChangeEvent) Pools.obtain(ChangeListener.ChangeEvent.class);
            if (!fire(event)) {
            }
            Pools.free(event);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.imageSliderGrip.getPrefWidth() * 2.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.imageSliderGrip.getPrefHeight();
    }
}
