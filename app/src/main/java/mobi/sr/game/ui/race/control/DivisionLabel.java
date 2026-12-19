package mobi.sr.game.ui.race.control;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.IDaypartStyle;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.NumberLabel;

/* JADX INFO: loaded from: classes3.dex */
public class DivisionLabel extends Container implements IDaypartStyle {
    private NumberLabel labelDay;
    private NumberLabel labelNight;

    private DivisionLabel(DivisionColor color, int value) {
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        this.labelDay = NumberLabel.newInstance(atlasRace, color == DivisionColor.RED ? "" : "");
        this.labelDay.setFillParent(true);
        addActor(this.labelDay);
        this.labelNight = NumberLabel.newInstance(atlasRace, color == DivisionColor.RED ? "" : "");
        this.labelNight.setFillParent(true);
        addActor(this.labelNight);
        setValue(value);
        pack();
    }

    public static DivisionLabel newInstance(DivisionColor color, int value) {
        DivisionLabel instance = new DivisionLabel(color, value);
        return instance;
    }

    public void setDigitSize(float digitSize) {
        this.labelDay.setDigitSize(digitSize);
        this.labelNight.setDigitSize(digitSize);
    }

    public void setValue(int value) {
        this.labelDay.setValue(value);
        this.labelNight.setValue(value);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return Math.max(this.labelDay.getPrefWidth(), this.labelNight.getPrefWidth());
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return Math.max(this.labelDay.getPrefHeight(), this.labelNight.getPrefHeight());
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setDayStyle() {
        this.labelDay.setVisible(true);
        this.labelNight.setVisible(false);
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setNightStyle() {
        this.labelDay.setVisible(false);
        this.labelNight.setVisible(true);
    }
}
