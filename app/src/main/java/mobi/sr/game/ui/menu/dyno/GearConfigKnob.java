package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.utils.OneTouchListener;

/* JADX INFO: loaded from: classes3.dex */
class GearConfigKnob extends Container {
    private float current;
    private Listener listener;
    private Image manipulator;
    private Drawable manipulatorActive;
    private Drawable manipulatorDisabled;
    private float max;
    private float min;
    private Image scale;
    private Image scale_line;
    private boolean active = false;

    interface Listener {
        void onCurrentChange(float f);
    }

    GearConfigKnob(float current, final float min, final float max, GearConfigWidget.GearConfigStyle style) {
        this.current = current;
        this.min = min;
        this.max = max;
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        this.manipulatorActive = new TextureRegionDrawable(atlas.findRegion("manipulator"));
        this.manipulatorDisabled = new TextureRegionDrawable(atlas.findRegion("manipulator_disabled"));
        this.manipulator = new Image(this.manipulatorDisabled);
        this.scale = new Image(style.scale);
        this.scale_line = new Image(style.scale_line);
        addActor(this.scale);
        addActor(this.scale_line);
        addActor(this.manipulator);
        this.manipulator.addListener(new OneTouchListener() { // from class: mobi.sr.game.ui.menu.dyno.GearConfigKnob.1
            final float delta;
            final float maxX;
            final float minX;
            private float offsetX;
            final float step;
            final float width;
            private final Vector2 vec = new Vector2();

            {
                this.width = GearConfigKnob.this.getWidth();
                this.delta = this.width / max;
                this.step = max / this.width;
                this.minX = min * this.delta;
                this.maxX = max * this.delta;
            }

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public boolean touchDown(InputEvent event, float x, float y, int button) {
                if (!GearConfigKnob.this.active) {
                    return false;
                }
                this.offsetX = x;
                return true;
            }

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public void touchDragged(InputEvent event, float x, float y) {
                if (GearConfigKnob.this.active && GearConfigKnob.this.listener != null) {
                    this.vec.x = x;
                    GearConfigKnob.this.manipulator.localToParentCoordinates(this.vec);
                    this.vec.x -= this.offsetX - (GearConfigKnob.this.manipulator.getWidth() * 0.5f);
                    float newX = MathUtils.clamp(this.vec.x, this.minX, this.maxX);
                    float newCurrent = newX * this.step;
                    GearConfigKnob.this.listener.onCurrentChange(newCurrent);
                }
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        if (active) {
            this.manipulator.setDrawable(this.manipulatorActive);
        } else {
            this.manipulator.setDrawable(this.manipulatorDisabled);
        }
    }

    public void setCurrent(float value) {
        this.current = value;
        float width = getWidth();
        float delta = width / this.max;
        this.manipulator.setPosition((this.current * delta) - (this.manipulator.getWidth() * 0.5f), 0.0f);
        this.scale_line.setWidth(this.manipulator.getX());
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        setCurrent(this.current);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 1092.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 62.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return 1092.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return 62.0f;
    }
}
