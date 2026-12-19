package mobi.sr.game.ui.garage.main;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class Cooldown extends Container {
    private Image background;
    private AdaptiveLabel labelAvailableTime;
    private AdaptiveLabel labelHours;
    private AdaptiveLabel labelMinutes;
    private AdaptiveLabel labelNoTryes;
    private AdaptiveLabel labelNotEnoughFuel;
    private AdaptiveLabel labelSeconds;
    private AdaptiveLabel labelSp1;
    private AdaptiveLabel labelSp2;
    private Table root;
    private Table table;
    private long time;

    private Cooldown() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setPatch(atlasGarage.createPatch("image_button_cooldown_bg"));
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        this.root.pad(2.0f, 30.0f, 2.0f, 10.0f);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle styleText = new AdaptiveLabel.AdaptiveLabelStyle();
        styleText.font = fontNeuropol;
        styleText.fontColor = new Color(-269938177);
        styleText.fontSize = 20.5f;
        AdaptiveLabel.AdaptiveLabelStyle styleTimer = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTimer.font = fontNeuropol;
        styleTimer.fontColor = new Color(-269938177);
        styleTimer.fontSize = 34.5f;
        this.labelNotEnoughFuel = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_MAIN_MENU_COOLDOWN_NOT_ENOUGH_FUEL", new Object[0]), styleText);
        this.labelNotEnoughFuel.setAlignment(1);
        this.labelNoTryes = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_MAIN_MENU_COOLDOWN_NO_TRYES", new Object[0]), styleText);
        this.labelNoTryes.setAlignment(1);
        this.table = new Table();
        this.labelHours = AdaptiveLabel.newInstance(styleTimer);
        this.labelHours.setAlignment(1);
        this.labelSp1 = AdaptiveLabel.newInstance(":", styleTimer);
        this.labelSp1.setAlignment(1);
        this.labelMinutes = AdaptiveLabel.newInstance(styleTimer);
        this.labelMinutes.setAlignment(1);
        this.labelSp2 = AdaptiveLabel.newInstance(":", styleTimer);
        this.labelSp2.setAlignment(1);
        this.labelSeconds = AdaptiveLabel.newInstance(styleTimer);
        this.labelSeconds.setAlignment(1);
        setNoTryes();
        setTouchable(Touchable.disabled);
        pack();
    }

    public static Cooldown newInstance() {
        Cooldown instance = new Cooldown();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return Math.max(this.background.getPrefWidth(), this.root.getPrefWidth());
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return Math.max(this.background.getPrefHeight(), this.root.getPrefHeight());
    }

    public void setTime(long time) {
        if (this.time != time) {
            this.time = time;
            int tsec = (int) (time / 1000);
            int sec = tsec % 60;
            int tmin = tsec / 60;
            int min = tmin % 60;
            int hours = tmin / 60;
            this.root.clear();
            this.table.clear();
            this.labelHours.setValue(hours);
            this.labelMinutes.setFormatText("%02d", Integer.valueOf(min));
            this.labelSeconds.setFormatText("%02d", Integer.valueOf(sec));
            if (hours > 0) {
                this.table.add(this.labelHours).minWidth(40.0f);
                this.table.add(this.labelSp1);
            }
            this.table.add(this.labelMinutes).minWidth(40.0f);
            this.table.add(this.labelSp2);
            this.table.add(this.labelSeconds).minWidth(40.0f);
            this.root.add(this.table);
        }
    }

    public void setNoTryes() {
        if (this.time != -1) {
            this.time = -1L;
            this.root.clear();
            this.root.add(this.labelNoTryes);
        }
    }

    public void setNotEnoughFuel() {
        if (this.time != -2) {
            this.time = -2L;
            this.root.clear();
            this.root.add(this.labelNotEnoughFuel);
        }
    }
}
