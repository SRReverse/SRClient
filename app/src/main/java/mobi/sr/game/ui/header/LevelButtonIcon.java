package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.utils.Pools;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class LevelButtonIcon extends Container {
    private Image bar;
    private Image bg;
    private OnFilledListener onFilledListener;
    private Vector2 u_vecUV2;
    private Vector2 u_vecUV;
    private float currentXp = 0.0f;
    private float maxXp = 10.0f;
    private float u_angle = 0.0f;
    private float u_start_angle = (float) Math.toRadians(87.0d);
    private float max_angle = (float) Math.toRadians(354.0d);
    private final Image.ImageCustomShaderParams shaderParams = new Image.ImageCustomShaderParams() { // from class: mobi.sr.game.ui.header.LevelButtonIcon.1
        @Override // mobi.sr.game.ui.base.Image.ImageCustomShaderParams
        public void onSetCustomShader(ShaderProgram shader) {
            shader.setUniformf("u_vecUV", LevelButtonIcon.this.u_vecUV);
            shader.setUniformf("u_vecUV2", LevelButtonIcon.this.u_vecUV2);
            shader.setUniformf("u_angle", LevelButtonIcon.this.u_start_angle + LevelButtonIcon.this.u_angle);
            shader.setUniformf("u_start_angle", LevelButtonIcon.this.u_start_angle);
        }
    };

    public interface OnFilledListener {
        void filled();
    }

    LevelButtonIcon() {
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        this.bg = new Image(atlas.findRegion("button_level_empty"));
        TextureAtlas.AtlasRegion region = atlas.findRegion("level_scale_full");
        this.bar = new Image(region);
        this.bar.setCustomShader(SRGame.getInstance().getShaderRadialCutRich());
        addActor(this.bg);
        addActor(this.bar);
        this.u_vecUV = new Vector2(region.getU(), region.getV());
        this.u_vecUV2 = new Vector2(region.getU2(), region.getV2());
        this.bar.setShaderParams(this.shaderParams);
    }

    public void setValues(float currentXp, float maxXp) {
        this.currentXp = currentXp;
        this.maxXp = maxXp;
        float xp = currentXp / maxXp;
        this.u_angle = this.max_angle * xp;
    }

    public void setValues(float currentXp) {
        this.currentXp = currentXp;
        float xp = currentXp / this.maxXp;
        this.u_angle = this.max_angle * xp;
    }

    public void updateXp(float xp, float maxXp) {
        this.maxXp = maxXp;
        if (xp != this.currentXp) {
            addAction(Actions.sequence(FillAction.newInstance(xp, 1.0f, Interpolation.sine), new Action() { // from class: mobi.sr.game.ui.header.LevelButtonIcon.2
                @Override // com.badlogic.gdx.scenes.scene2d.Action
                public boolean act(float delta) {
                    if (LevelButtonIcon.this.getPlenum() >= 1.0f && LevelButtonIcon.this.onFilledListener != null) {
                        LevelButtonIcon.this.onFilledListener.filled();
                        return true;
                    }
                    return true;
                }
            }));
        }
    }

    public void setOnFilledListener(OnFilledListener listener) {
        this.onFilledListener = listener;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public float getPlenum() {
        return this.u_angle / this.max_angle;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return 94.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return 94.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return getHeight();
    }

    public static class FillAction extends TemporalAction {
        private float end;
        private float start;

        public static FillAction newInstance(float value, float duration, Interpolation interpolation) {
            FillAction instance = (FillAction) Pools.obtain(FillAction.class);
            instance.setDuration(duration);
            instance.setValue(value);
            instance.setInterpolation(interpolation);
            return instance;
        }

        public void setValue(float value) {
            this.end = value;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
        protected void begin() {
            this.start = ((LevelButtonIcon) this.target).getPlenum();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
        protected void update(float percent) {
            ((LevelButtonIcon) this.target).setValues(this.start + ((this.end - this.start) * percent));
        }
    }
}
