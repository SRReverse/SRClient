package mobi.sr.game.ui.challenge;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import mobi.square.utils.TimeConst;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeCooldownWidget extends Container {
    private AdaptiveLabel labelMinUnit;
    private AdaptiveLabel labelMinValue;
    private AdaptiveLabel labelSecUnit;
    private AdaptiveLabel labelSecValue;
    private AdaptiveLabel labelTitle;
    private Table root;
    private Table table;
    private Background background = Background.newInstance();

    private ChallengeCooldownWidget() {
        this.background.setFillParent(true);
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        AdaptiveLabel.AdaptiveLabelStyle fontTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        fontTitle.font = fontTahoma;
        fontTitle.fontColor = Color.WHITE;
        fontTitle.fontSize = 54.0f;
        this.labelTitle = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CHALLENGE_COOLDOWN_WIDGET_TITLE", new Object[0]), fontTitle);
        this.labelTitle.setAlignment(1);
        AdaptiveLabel.AdaptiveLabelStyle styleTahoma = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTahoma.font = fontTahoma;
        styleTahoma.fontColor = Color.WHITE;
        styleTahoma.fontSize = 48.0f;
        AdaptiveLabel.AdaptiveLabelStyle styleNeuropol = new AdaptiveLabel.AdaptiveLabelStyle();
        styleNeuropol.font = fontNeuropol;
        styleNeuropol.fontColor = Color.WHITE;
        styleNeuropol.fontSize = 54.0f;
        this.labelMinValue = AdaptiveLabel.newInstance(styleNeuropol);
        this.labelMinValue.setAlignment(16);
        this.labelMinUnit = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CHALLENGE_COOLDOWN_WIDGET_MIN", new Object[0]), styleTahoma);
        this.labelSecValue = AdaptiveLabel.newInstance(styleNeuropol);
        this.labelSecValue.setAlignment(16);
        this.labelSecUnit = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_CHALLENGE_COOLDOWN_WIDGET_SEC", new Object[0]), styleTahoma);
        this.table = new Table();
        this.table.add(this.labelMinValue).minWidth(140.0f);
        this.table.add(this.labelMinUnit).padRight(8.0f);
        this.table.add(this.labelSecValue).minWidth(140.0f);
        this.table.add(this.labelSecUnit);
        this.root.add(this.labelTitle).padBottom(8.0f).row();
        this.root.add(this.table).row();
        setRemainTime(TimeConst.HALF_HOUR_MS);
    }

    public static ChallengeCooldownWidget newInstance() {
        ChallengeCooldownWidget instance = new ChallengeCooldownWidget();
        return instance;
    }

    public void setRemainTime(long remainTime) {
        this.table.setVisible(true);
        long remainTimeSec = remainTime / 1000;
        long sec = remainTimeSec % 60;
        long min = remainTimeSec / 60;
        if (min > 0) {
            this.labelMinValue.setVisible(true);
            this.labelMinUnit.setVisible(true);
            this.labelMinValue.setValue(min);
        } else {
            this.labelMinValue.setVisible(false);
            this.labelMinUnit.setVisible(false);
        }
        this.labelSecValue.setFormatText("%02d", Long.valueOf(sec));
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.background.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.background.getPrefHeight();
    }

    public static class Background extends Widget {
        private static final float FRAME_WIDTH = 850.0f;
        private static final float SPEED = 250.0f;
        private TextureRegion background;
        private TextureRegion line;
        private float offset;
        private TextureRegion region;

        private Background() {
            TextureAtlas atlasChallenge = SRGame.getInstance().getAtlas("atlas/Challenge.pack");
            this.background = atlasChallenge.findRegion("challenge_cooldown_bg");
            this.line = atlasChallenge.findRegion("challenge_cooldown_line");
            this.region = new TextureRegion();
            this.offset = 0.0f;
        }

        public static Background newInstance() {
            Background instance = new Background();
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Actor
        public void act(float delta) {
            super.act(delta);
            this.offset += 250.0f * delta;
            this.offset %= this.line.getRegionWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
        public void draw(Batch batch, float parentAlpha) {
            validate();
            Color color = getColor();
            batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
            float x = getX();
            float y = getY();
            float width = getWidth();
            float height = getHeight();
            batch.draw(this.background, x, y, width, height);
            float lineWidth = this.line.getRegionWidth();
            float lineHeight = this.line.getRegionHeight();
            float offset = this.offset;
            float x1 = ((0.5f * width) + x) - 425.0f;
            float x2 = (0.5f * width) + x + 425.0f;
            for (float lx = (-lineWidth) + offset; lx < width + lineWidth; lx += lineWidth) {
                this.region.setRegion(this.line);
                if (lx <= x1 - lineWidth || lx >= x2) {
                    batch.draw(this.line, lx, y, lineWidth, lineHeight);
                } else if (lx < x1) {
                    this.region.setU2(((this.region.getU2() - this.region.getU()) * (x1 - lx)) / lineWidth);
                    batch.draw(this.region, lx, y, x1 - lx, lineHeight);
                } else if (lx > x2 - lineWidth) {
                    this.region.setU(this.region.getU() + (((this.region.getU2() - this.region.getU()) * (x2 - lx)) / lineWidth));
                    batch.draw(this.region, x2, y, lineWidth - (x2 - lx), lineHeight);
                }
            }
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.background.getRegionWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.background.getRegionHeight();
        }
    }
}
