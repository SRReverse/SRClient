package mobi.sr.game.ui.race.control;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Affine2;
import com.badlogic.gdx.math.MathUtils;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class HeatingTiresWidget extends Container {
    private Image bg;
    private float current;
    private AdaptiveLabel label;
    private TextureRegion lineRegion;
    private int newRegionWidth;
    private int regionHeight;
    private int regionWidth;
    private int regionX;
    private int regionY;
    private float target;
    private Affine2 transform;

    HeatingTiresWidget() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        this.bg = new Image(atlas.findRegion("tire_heat_indicator"));
        addActor(this.bg);
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = SRGame.getInstance().getFontTahoma();
        style.fontColor = Color.WHITE;
        style.fontSize = 26.0f;
        this.label = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_TIRES_HEAT_INDICATOR", new Object[0]), style);
        addActor(this.label);
        this.lineRegion = atlas.findRegion("tire_heat_indicator_line");
        this.regionX = this.lineRegion.getRegionX();
        this.regionY = this.lineRegion.getRegionY();
        this.regionWidth = this.lineRegion.getRegionWidth();
        this.regionHeight = this.lineRegion.getRegionHeight();
        this.transform = new Affine2();
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
            float deltaRpm = this.target - this.current;
            if (delta > 0.3f && delta < 1.0f) {
                deltaRpm *= delta;
            } else if (delta < 0.3f) {
                deltaRpm *= 0.3f;
            }
            if (this.current != this.target) {
                this.current += deltaRpm;
                this.newRegionWidth = (int) (this.regionWidth * this.current);
                this.lineRegion.setRegion(this.regionX, this.regionY, this.newRegionWidth, this.regionHeight);
            }
            if (this.target < 0.0f) {
                this.target = 0.0f;
            }
            if (this.current < 0.0f) {
                this.current = 0.0f;
            }
        }
    }

    public void setTemperatureProgress(float progress) {
        this.target = MathUtils.clamp(progress, 0.0f, 1.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.label.setPosition(90.0f, (getHeight() - this.label.getHeight()) - 5.0f);
        this.transform.translate(getX() - 7.0f, getY());
        this.transform.shear(0.44f, 0.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
            batch.draw(this.lineRegion, this.newRegionWidth, this.regionHeight, this.transform);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return this.bg.getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.bg.getHeight();
    }
}
