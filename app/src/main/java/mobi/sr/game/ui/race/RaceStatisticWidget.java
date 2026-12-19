package mobi.sr.game.ui.race;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class RaceStatisticWidget extends Container {
    private Image background;
    private SRSound blopSound;
    private AdaptiveLabel labelName;
    private AdaptiveLabel labelValue;
    private Table root;

    private RaceStatisticWidget(String name) {
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        this.background = new Image(atlasRace.findRegion("race_statistic_bg"));
        addActor(this.background);
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = SRGame.getInstance().getFontTahoma();
        style.fontColor = Color.LIGHT_GRAY;
        style.fontSize = 72.0f;
        this.labelName = AdaptiveLabel.newInstance(style);
        this.labelName.setText(name);
        AdaptiveLabel.AdaptiveLabelStyle styleValue = new AdaptiveLabel.AdaptiveLabelStyle();
        styleValue.font = SRGame.getInstance().getFontTahoma();
        styleValue.fontColor = Color.valueOf("fdfcaa");
        styleValue.fontSize = 72.0f;
        this.labelValue = AdaptiveLabel.newInstance(styleValue);
        this.labelValue.setText("--");
        this.root = new Table();
        this.root.add(this.labelName).padRight(30.0f);
        this.root.add(this.labelValue).padRight(50.0f);
        addActor(this.root);
        this.blopSound = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }

    public void playSound() {
        this.blopSound.stop();
        this.blopSound.play();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.root.pack();
        this.root.setPosition(getWidth() - this.root.getWidth(), (getHeight() * 0.5f) - (this.root.getHeight() * 0.5f));
    }

    public static RaceStatisticWidget newInstance(String name) {
        RaceStatisticWidget instance = new RaceStatisticWidget(name);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return this.background.getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return this.background.getHeight();
    }

    public void setValue(String value) {
        this.labelValue.setText(value);
        this.root.pack();
        this.root.setPosition(getWidth() - this.root.getWidth(), (getHeight() * 0.5f) - (this.root.getHeight() * 0.5f));
    }
}
