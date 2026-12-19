package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.police.CarNumber;

/* JADX INFO: loaded from: classes3.dex */
public class CarNumberWidget extends CarNumberWidgetBase {
    private CarNumber carNumber;
    private Image effect;
    private AdaptiveLabel number1;
    private AdaptiveLabel number2;
    private AdaptiveLabel number3;

    protected CarNumberWidget() {
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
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
        this.number1 = AdaptiveLabel.newInstance(styleNumberLetter);
        this.number2 = AdaptiveLabel.newInstance(styleNumberDigit);
        this.number3 = AdaptiveLabel.newInstance(styleNumberLetter);
        this.tableNumber.add(this.number1).padBottom(6.0f);
        this.tableNumber.add(this.number2).padLeft(6.0f).padRight(6.0f);
        this.tableNumber.add(this.number3).padBottom(6.0f);
        this.effect = new Image();
        this.effect.setVisible(false);
        this.effect.setRegion(atlas.findRegion("car_number_effect_shine_orange"));
        addActor(this.effect);
        this.effect.toBack();
    }

    public static CarNumberWidget newInstance() {
        CarNumberWidget instance = new CarNumberWidget();
        instance.pack();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
    }

    @Override // mobi.sr.game.ui.CarNumberWidgetBase, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        float scaleX = this.effect.getPrefWidth() / getPrefWidth();
        float scaleY = this.effect.getPrefHeight() / getPrefHeight();
        this.effect.setSize(width * scaleX, height * scaleY);
        this.effect.setPosition(width * 0.5f, height * 0.5f, 1);
    }

    public CarNumber getCarNumber() {
        return this.carNumber;
    }

    public void setCarNumber(CarNumber carNumber) {
        this.carNumber = carNumber;
        if (carNumber == null) {
            this.number1.setEmptyText();
            this.number2.setEmptyText();
            this.number3.setEmptyText();
            this.region.setEmptyText();
            setTransit(false);
            return;
        }
        char[] seria = carNumber.getSeria();
        char[] number = carNumber.getNumber();
        char[] region = carNumber.getRegion();
        StringBuilder builder = new StringBuilder();
        if (carNumber.isTransit()) {
            if (seria.length > 1) {
                builder.append(seria[0]);
                builder.append(seria[1]);
                this.number1.setText(builder);
                builder.setLength(0);
            }
            builder.append(number);
            this.number2.setText(builder);
            builder.setLength(0);
            if (seria.length > 2) {
                builder.append(seria[2]);
                this.number3.setText(builder);
                builder.setLength(0);
            }
        } else {
            if (seria.length > 0) {
                builder.append(seria[0]);
                this.number1.setText(builder);
                builder.setLength(0);
            }
            builder.append(number);
            this.number2.setText(builder);
            builder.setLength(0);
            if (seria.length > 1) {
                builder.append(seria, 1, seria.length - 1);
                this.number3.setText(builder);
                builder.setLength(0);
            }
        }
        builder.append(region);
        this.region.setText(builder);
        setTransit(carNumber.isTransit());
    }

    public void update() {
        setCarNumber(this.carNumber);
    }

    public void setEffectVisible(boolean visible) {
        this.effect.setVisible(visible);
    }

    public boolean isEffectVisible() {
        return this.effect.isVisible();
    }
}
