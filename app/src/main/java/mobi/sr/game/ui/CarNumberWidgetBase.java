package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public abstract class CarNumberWidgetBase extends Container {
    private Image background;
    private AdaptiveLabel country;
    private Drawable drawableTransit;
    private Drawable drawableUsual;
    private Image flag;
    private boolean isTransit;
    protected AdaptiveLabel region;
    protected Table tableNumber;
    protected Table tableRegion;

    protected CarNumberWidgetBase() {
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
        this.drawableUsual = new TextureRegionDrawable(atlas.findRegion("car_number_bg"));
        this.drawableTransit = new TextureRegionDrawable(atlas.findRegion("car_number_transit_bg"));
        this.background = new Image();
        this.background.setDrawable(this.drawableUsual);
        this.background.setFillParent(true);
        addActor(this.background);
        AdaptiveLabel.AdaptiveLabelStyle styleNumberLetter = new AdaptiveLabel.AdaptiveLabelStyle();
        styleNumberLetter.font = font;
        styleNumberLetter.fontSize = 56.0f;
        styleNumberLetter.fontColor = Color.BLACK;
        AdaptiveLabel.AdaptiveLabelStyle styleNumberDigit = new AdaptiveLabel.AdaptiveLabelStyle();
        styleNumberDigit.font = font;
        styleNumberDigit.fontSize = 82.0f;
        styleNumberDigit.fontColor = Color.BLACK;
        AdaptiveLabel.AdaptiveLabelStyle styleRegion = new AdaptiveLabel.AdaptiveLabelStyle();
        styleRegion.font = font;
        styleRegion.fontSize = 56.0f;
        styleRegion.fontColor = Color.BLACK;
        AdaptiveLabel.AdaptiveLabelStyle styleCountry = new AdaptiveLabel.AdaptiveLabelStyle();
        styleCountry.font = font;
        styleCountry.fontSize = 24.0f;
        styleCountry.fontColor = Color.BLACK;
        this.tableNumber = new Table();
        this.tableNumber.defaults().bottom();
        this.tableNumber.center().bottom();
        this.tableRegion = new Table();
        this.region = AdaptiveLabel.newInstance(styleRegion);
        this.flag = new Image();
        this.flag.setRegion(atlas.findRegion("flag_ru"));
        this.country = AdaptiveLabel.newInstance("RUS", styleCountry);
        this.tableRegion.add(this.region).colspan(2).expand().row();
        this.tableRegion.add(this.country).padBottom(6.0f);
        this.tableRegion.add(this.flag).padBottom(6.0f);
        addActor(this.tableNumber);
        addActor(this.tableRegion);
        this.isTransit = false;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.tableNumber.setBounds(0.012f * width, height * 0.044f, 0.746f * width, height * 0.912f);
        this.tableRegion.setBounds(0.764f * width, height * 0.044f, 0.224f * width, height * 0.912f);
    }

    public boolean isTransit() {
        return this.isTransit;
    }

    public void setTransit(boolean isTransit) {
        this.isTransit = isTransit;
        if (this.isTransit) {
            this.background.setDrawable(this.drawableTransit);
        } else {
            this.background.setDrawable(this.drawableUsual);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.background.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.background.getPrefHeight();
    }
}
