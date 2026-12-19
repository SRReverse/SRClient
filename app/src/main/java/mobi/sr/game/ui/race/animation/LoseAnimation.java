package mobi.sr.game.ui.race.animation;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.base.AnimationWidget;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class LoseAnimation extends EngineAnimation {
    private Image engine_lose_l10_muffler_2_right;
    private Image engine_lose_l11_muffler_2_left;
    private Image engine_lose_l12_nulevik_left;
    private Image engine_lose_l13_nulevik_right;
    private Image engine_lose_l14_center_back;
    private Image engine_lose_l15_metal_part_1_left;
    private Image engine_lose_l16_metal_part_1_right;
    private Image engine_lose_l17_fan_1_screw;
    private Image engine_lose_l17_fan_1_screw_shadow;
    private Image engine_lose_l18_fan_2_left_screw;
    private Image engine_lose_l18_fan_2_left_screw_shadow;
    private Image engine_lose_l19_fan_3_right_screw;
    private Image engine_lose_l19_fan_3_right_screw_shadow;
    private Image engine_lose_l1_title_center;
    private Image engine_lose_l20_fan_back;
    private Image engine_lose_l2_head_light_1_left;
    private Image engine_lose_l3_head_light_2_left;
    private Image engine_lose_l4_head_light_1_right;
    private Image engine_lose_l5_head_light_2_right;
    private Image engine_lose_l6_metal_part_2_right;
    private Image engine_lose_l7_metal_part_2_left;
    private Image engine_lose_l8_muffler_1_right;
    private Image engine_lose_l9_muffler_1_left;
    private AnimationWidget engine_lose_smoke_p1;
    private AnimationWidget engine_lose_smoke_p2;
    private Sound soundLose = SRGame.getInstance().getSound(SRSounds.LOSE);

    public LoseAnimation(TextureAtlas atlas) {
        this.engine_lose_smoke_p2 = addAnimation(atlas, 0.04f, "engine_lose_smoke_p2");
        this.engine_lose_smoke_p1 = addAnimation(atlas, 0.04f, "engine_lose_smoke_p1");
        this.engine_lose_l20_fan_back = addImage(atlas, "engine_lose_l20_fan_back");
        this.engine_lose_l19_fan_3_right_screw = addImage(atlas, "engine_lose_l19_fan_3_right_screw");
        this.engine_lose_l19_fan_3_right_screw.setFillParent(false);
        this.engine_lose_l18_fan_2_left_screw = addImage(atlas, "engine_lose_l18_fan_2_left_screw");
        this.engine_lose_l18_fan_2_left_screw.setFillParent(false);
        this.engine_lose_l17_fan_1_screw = addImage(atlas, "engine_lose_l17_fan_1_screw");
        this.engine_lose_l17_fan_1_screw.setFillParent(false);
        this.engine_lose_l19_fan_3_right_screw_shadow = addImage(atlas, "engine_lose_l19_fan_3_right_screw_shadow");
        this.engine_lose_l19_fan_3_right_screw_shadow.setFillParent(false);
        this.engine_lose_l19_fan_3_right_screw_shadow.setVisible(false);
        this.engine_lose_l18_fan_2_left_screw_shadow = addImage(atlas, "engine_lose_l18_fan_2_left_screw_shadow");
        this.engine_lose_l18_fan_2_left_screw_shadow.setFillParent(false);
        this.engine_lose_l18_fan_2_left_screw_shadow.setVisible(false);
        this.engine_lose_l17_fan_1_screw_shadow = addImage(atlas, "engine_lose_l17_fan_1_screw_shadow");
        this.engine_lose_l17_fan_1_screw_shadow.setFillParent(false);
        this.engine_lose_l17_fan_1_screw_shadow.setVisible(false);
        this.engine_lose_l16_metal_part_1_right = addImage(atlas, "engine_lose_l16_metal_part_1_right");
        this.engine_lose_l15_metal_part_1_left = addImage(atlas, "engine_lose_l15_metal_part_1_left");
        this.engine_lose_l14_center_back = addImage(atlas, "engine_lose_l14_center_back");
        this.engine_lose_l13_nulevik_right = addImage(atlas, "engine_lose_l13_nulevik_right");
        this.engine_lose_l12_nulevik_left = addImage(atlas, "engine_lose_l12_nulevik_left");
        this.engine_lose_l11_muffler_2_left = addImage(atlas, "engine_lose_l11_muffler_2_left");
        this.engine_lose_l10_muffler_2_right = addImage(atlas, "engine_lose_l10_muffler_2_right");
        this.engine_lose_l9_muffler_1_left = addImage(atlas, "engine_lose_l9_muffler_1_left");
        this.engine_lose_l8_muffler_1_right = addImage(atlas, "engine_lose_l8_muffler_1_right");
        this.engine_lose_l7_metal_part_2_left = addImage(atlas, "engine_lose_l7_metal_part_2_left");
        this.engine_lose_l6_metal_part_2_right = addImage(atlas, "engine_lose_l6_metal_part_2_right");
        this.engine_lose_l5_head_light_2_right = addImage(atlas, "engine_lose_l5_head_light_4_right");
        this.engine_lose_l4_head_light_1_right = addImage(atlas, "engine_lose_l4_head_light_3_right");
        this.engine_lose_l3_head_light_2_left = addImage(atlas, "engine_lose_l3_head_light_2_left");
        this.engine_lose_l2_head_light_1_left = addImage(atlas, "engine_lose_l2_head_light_1_left");
        this.engine_lose_l1_title_center = addImage(atlas, "engine_lose_l1_title_center");
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        this.engine_lose_l19_fan_3_right_screw_shadow.setPosition(this.engine_lose_l19_fan_3_right_screw.getX(), this.engine_lose_l19_fan_3_right_screw.getY());
        this.engine_lose_l18_fan_2_left_screw_shadow.setPosition(this.engine_lose_l18_fan_2_left_screw.getX(), this.engine_lose_l18_fan_2_left_screw.getY());
        this.engine_lose_l17_fan_1_screw_shadow.setPosition(this.engine_lose_l17_fan_1_screw.getX(), this.engine_lose_l17_fan_1_screw.getY());
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.engine_lose_l19_fan_3_right_screw.setSize(width, height);
        this.engine_lose_l18_fan_2_left_screw.setSize(width, height);
        this.engine_lose_l17_fan_1_screw.setSize(width, height);
        this.engine_lose_l19_fan_3_right_screw_shadow.setSize(width, height);
        this.engine_lose_l18_fan_2_left_screw_shadow.setSize(width, height);
        this.engine_lose_l17_fan_1_screw_shadow.setSize(width, height);
        this.engine_lose_l17_fan_1_screw.setOrigin(0.5005208f * width, 0.6148148f * height);
        this.engine_lose_l18_fan_2_left_screw.setOrigin(0.39322916f * width, 0.5546296f * height);
        this.engine_lose_l19_fan_3_right_screw.setOrigin(0.6078125f * width, 0.5550926f * height);
    }

    private static Action newVibration(float duration) {
        VibrationAction action = new VibrationAction(duration, Interpolation.pow2Out);
        action.setDuration(duration);
        return action;
    }

    @Override // mobi.sr.game.ui.UIUtils.Playable
    public void play() {
        if (this.soundLose != null) {
            this.soundLose.play();
        }
        this.engine_lose_smoke_p1.replay();
        this.engine_lose_smoke_p2.replay();
        float duration = Math.max(this.engine_lose_smoke_p1.getDuration(), this.engine_lose_smoke_p2.getDuration());
        float rotate = duration * 360.0f;
        this.engine_lose_l17_fan_1_screw.clearActions();
        this.engine_lose_l19_fan_3_right_screw.clearActions();
        this.engine_lose_l18_fan_2_left_screw.clearActions();
        this.engine_lose_l17_fan_1_screw.setRotation(0.0f);
        this.engine_lose_l19_fan_3_right_screw.setRotation(0.0f);
        this.engine_lose_l18_fan_2_left_screw.setRotation(0.0f);
        this.engine_lose_l17_fan_1_screw.addAction(Actions.parallel(Actions.rotateTo(rotate, duration, Interpolation.pow2Out), newVibration(duration)));
        this.engine_lose_l19_fan_3_right_screw.addAction(Actions.parallel(Actions.rotateTo(rotate, duration, Interpolation.pow2Out), newVibration(duration)));
        this.engine_lose_l18_fan_2_left_screw.addAction(Actions.parallel(Actions.rotateTo(rotate, duration, Interpolation.pow2Out), newVibration(duration)));
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 1920.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 1080.0f;
    }

    @Override // mobi.sr.game.ui.race.animation.EngineAnimation
    public boolean isFinished() {
        return this.engine_lose_smoke_p1.isFinished();
    }

    @Override // mobi.sr.game.ui.race.animation.EngineAnimation
    public float getAnimationDuration() {
        return this.engine_lose_smoke_p1.getDuration();
    }

    public static class VibrationAction extends TemporalAction {
        private static final float[] X = {-4.0f, -4.0f, 4.0f, 4.0f};
        private static final float[] Y = {-4.0f, 4.0f, 4.0f, -4.0f};

        public VibrationAction(float duration, Interpolation interpolation) {
            super(duration, interpolation);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
        protected void update(float percent) {
            float duration = getDuration();
            int count = MathUtils.ceil(duration / 0.15f);
            float speed = duration / count;
            float t = duration * percent;
            float a = percent == 1.0f ? speed : t % speed;
            int i = MathUtils.ceil(t / speed) % 4;
            int j = (i + 1) % 4;
            float x = MathUtils.lerp(X[i], X[j], a / speed);
            float y = MathUtils.lerp(Y[i], Y[j], a / speed);
            getTarget().setPosition(x, y);
        }
    }
}
