package mobi.sr.game.stages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Scaling;
import com.facebook.appevents.AppEventsConstants;
import mobi.square.lifecycle.ScreenBase;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRBaseAssets;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public abstract class LoadingStageBase extends SRStageBase {
    private Image background;
    private ProgressWidget progressWidget;
    private Table root;

    public LoadingStageBase(ScreenBase parent) {
        super(parent);
        Texture textureBg = (Texture) SRGame.getInstance().getAsset(SRBaseAssets.TEXTURE_LOADING_BG);
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setScaling(Scaling.fill);
        this.background.setTexture(textureBg);
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.progressWidget = ProgressWidget.newInstance();
        this.root.add().expand().row();
        this.root.add(this.progressWidget).fillX().padLeft(32.0f).padRight(32.0f).padBottom(32.0f).row();
    }

    protected void setOperationName(String name) {
        this.progressWidget.setOperationName(name);
    }

    protected void setPercent(float percent) {
        this.progressWidget.setPercent(percent);
    }

    protected void setTargetPercent(float percent) {
        this.progressWidget.setTargetPercent(percent);
    }

    protected void setProgressInfo(String info) {
        this.progressWidget.setProgressInfo(info);
    }

    protected boolean isAnimationFinished() {
        return this.progressWidget.isAnimationFinished();
    }

    @Override // mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage
    public void act(float delta) {
        super.act(delta);
    }

    private static class ProgressWidget extends Container {
        private AdaptiveLabel labelLoading;
        private AdaptiveLabel labelOperationName;
        private AdaptiveLabel labelPercentValue;
        private float percent;
        private String progressInfo;
        private ProgressLineWidget progressLineWidget;
        private Table root;
        private Table table;
        private float targetPercent;

        private ProgressWidget() {
            DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            AdaptiveLabel.AdaptiveLabelStyle styleLoading = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLoading.font = fontNeuropol;
            styleLoading.fontColor = new Color(-100353);
            styleLoading.fontSize = 32.0f;
            AdaptiveLabel.AdaptiveLabelStyle styleOperationName = new AdaptiveLabel.AdaptiveLabelStyle();
            styleOperationName.font = fontNeuropol;
            styleOperationName.fontColor = new Color(-100353);
            styleOperationName.fontSize = 52.0f;
            this.table = new Table();
            this.labelOperationName = AdaptiveLabel.newInstance(styleOperationName);
            this.labelLoading = AdaptiveLabel.newInstance(SRGame.getInstance().getBaseString("L_LOADING_STAGE_LOADING"), styleLoading);
            this.labelPercentValue = AdaptiveLabel.newInstance(AppEventsConstants.EVENT_PARAM_VALUE_NO, styleLoading);
            this.labelPercentValue.setAlignment(16);
            this.table.add(this.labelLoading);
            this.table.add(this.labelPercentValue).minWidth(130.0f);
            this.progressLineWidget = ProgressLineWidget.newInstance();
            this.root.add(this.labelOperationName).left().padBottom(15.0f).row();
            this.root.add(this.table).expandX().left().row();
            this.root.add(this.progressLineWidget).fillX().row();
            this.targetPercent = -1.0f;
            setTargetPercent(0.0f);
        }

        public static ProgressWidget newInstance() {
            ProgressWidget instance = new ProgressWidget();
            return instance;
        }

        @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
        public void act(float delta) {
            super.act(delta);
            if (this.percent != this.targetPercent) {
                float dp = 1.5f * delta;
                float sign = Math.signum(this.targetPercent - this.percent);
                if (Math.abs(this.targetPercent - this.percent) <= dp) {
                    setPercent(this.targetPercent);
                } else {
                    setPercent(this.percent + (dp * sign));
                }
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.root.getPrefWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.root.getPrefHeight();
        }

        public void setOperationName(String operationName) {
            this.labelOperationName.setText(operationName);
        }

        public float getPercent() {
            return this.percent;
        }

        public void setPercent(float percent) {
            if (this.percent != percent) {
                float percent2 = MathUtils.clamp(percent, 0.0f, 1.0f);
                this.percent = percent2;
                this.progressLineWidget.setPercent(percent2);
            }
        }

        public float getTargetPercent() {
            return this.targetPercent;
        }

        public void setTargetPercent(float targetPercent) {
            this.targetPercent = targetPercent;
            if (this.percent > targetPercent) {
                setPercent(targetPercent);
            }
        }

        public boolean isAnimationFinished() {
            return this.percent == this.targetPercent;
        }

        public void setProgressInfo(String info) {
            this.labelPercentValue.setText(info);
        }
    }

    private static class ProgressLineWidget extends Widget {
        private static final float ITEM_HEIGHT = 76.0f;
        private static final float ITEM_WIDTH = 69.0f;
        private float percent;
        private TextureRegion regionActive;
        private TextureRegion regionInactive;

        private ProgressLineWidget() {
            TextureAtlas atlasBase = (TextureAtlas) SRGame.getInstance().getAsset(SRBaseAssets.ATLAS_BASE);
            this.regionActive = atlasBase.findRegion("progress_line_active");
            this.regionInactive = atlasBase.findRegion("progress_line_inactive");
            this.percent = 0.0f;
        }

        public static ProgressLineWidget newInstance() {
            ProgressLineWidget instance = new ProgressLineWidget();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
        public void draw(Batch batch, float parentAlpha) {
            super.draw(batch, parentAlpha);
            float width = getWidth();
            int count = MathUtils.floor(width / ITEM_WIDTH);
            if (count != 0) {
                Color color = getColor();
                float widgetAlpha = color.a * parentAlpha;
                float x = getX();
                float y = getY();
                int prg = MathUtils.floor(count * this.percent);
                float itemWidth = width / count;
                for (int i = 0; i < prg; i++) {
                    color.a = widgetAlpha;
                    batch.setColor(color.r, color.g, color.b, widgetAlpha);
                    batch.draw(this.regionInactive, (((i * itemWidth) + x) + (0.5f * itemWidth)) - (this.regionInactive.getRegionWidth() * 0.5f), (38.0f + y) - (this.regionInactive.getRegionHeight() * 0.5f), this.regionInactive.getRegionWidth(), this.regionInactive.getRegionHeight());
                    float alpha = Interpolation.pow2.apply(prg == 1 ? 1.0f : i / prg);
                    batch.setColor(color.r, color.g, color.b, widgetAlpha * alpha);
                    batch.draw(this.regionActive, (((i * itemWidth) + x) + (0.5f * itemWidth)) - (this.regionActive.getRegionWidth() * 0.5f), (38.0f + y) - (this.regionActive.getRegionHeight() * 0.5f), this.regionActive.getRegionWidth(), this.regionActive.getRegionHeight());
                }
            }
        }

        public float getPercent() {
            return this.percent;
        }

        public void setPercent(float percent) {
            this.percent = MathUtils.clamp(percent, 0.0f, 1.0f);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return ITEM_WIDTH;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return ITEM_HEIGHT;
        }
    }
}
