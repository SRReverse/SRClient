package mobi.sr.game.ui.race;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.IDaypartStyle;
import mobi.sr.game.ui.ITimesOfDay;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class StopwatchWidget extends Container implements IDaypartStyle, ITimesOfDay {
    private Image background;
    private Drawable bgDay;
    private Drawable bgNight;
    private AdaptiveLabel labelMilsec;
    private AdaptiveLabel labelMin;
    private AdaptiveLabel labelSec;
    private Image left;
    private Image right;
    private Table root;
    private Table table;
    private TimesOfDay timesOfDay;
    private float _time = 0.0f;

    public StopwatchWidget() {
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        DistanceFieldFont font = SRGame.getInstance().getFontTickingTimeBombbb();
        this.bgDay = new TextureRegionDrawable(atlasRace.findRegion("stopwatch_bg_day"));
        this.bgNight = new TextureRegionDrawable(atlasRace.findRegion("stopwatch_bg_night"));
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setDrawable(this.bgDay);
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.left = new Image();
        this.left.setRegion(atlasRace.findRegion("stopwatch_left"));
        this.right = new Image();
        this.right.setRegion(atlasRace.findRegion("stopwatch_right"));
        AdaptiveLabel.AdaptiveLabelStyle styleMin = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMin.font = font;
        styleMin.fontColor = Color.WHITE;
        styleMin.fontSize = 72.0f;
        this.labelMin = AdaptiveLabel.newInstance(styleMin);
        this.labelMin.setLayoutEnabled(false);
        AdaptiveLabel.AdaptiveLabelStyle styleSec = new AdaptiveLabel.AdaptiveLabelStyle();
        styleSec.font = font;
        styleSec.fontColor = Color.WHITE;
        styleSec.fontSize = 72.0f;
        this.labelSec = AdaptiveLabel.newInstance(styleSec);
        this.labelSec.setLayoutEnabled(false);
        AdaptiveLabel.AdaptiveLabelStyle styleMinSec = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMinSec.font = font;
        styleMinSec.fontColor = Color.WHITE;
        styleMinSec.fontSize = 48.0f;
        this.labelMilsec = AdaptiveLabel.newInstance(styleMinSec);
        this.labelMilsec.setLayoutEnabled(false);
        this.table = new Table();
        this.table.add(this.labelMin).width(36.0f);
        this.table.add(this.labelSec).width(72.0f).padRight(16.0f).padLeft(16.0f);
        this.table.add(this.labelMilsec).width(72.0f).bottom();
        this.root.add(this.left);
        this.root.add(this.table).grow();
        this.root.add(this.right);
        pack();
    }

    public static StopwatchWidget newInstance() {
        StopwatchWidget instance = new StopwatchWidget();
        return instance;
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

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.background.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.background.getPrefHeight();
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public TimesOfDay getTimesOfDay() {
        return this.timesOfDay;
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public void setTimesOfDay(TimesOfDay timesOfDay) {
        this.timesOfDay = timesOfDay;
        if (this.timesOfDay == TimesOfDay.NIGHT || this.timesOfDay == TimesOfDay.EVENING) {
            setNightStyle();
        } else {
            setDayStyle();
        }
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setDayStyle() {
        this.background.setDrawable(this.bgDay);
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setNightStyle() {
        this.background.setDrawable(this.bgNight);
    }

    public void setTime(float time) {
        if (this._time != time) {
            this._time = time;
            int time3 = MathUtils.ceil(1000.0f * time);
            int milsec = time3 % 1000;
            int tsec = time3 / 1000;
            int sec = tsec % 60;
            int min = tsec / 60;
            String strMin = String.format("%01d", Integer.valueOf(min));
            String strSec = String.format("%02d", Integer.valueOf(sec));
            String strMilsec = String.format("%03d", Integer.valueOf(milsec));
            this.labelMin.setText(strMin);
            this.labelSec.setText(strSec);
            this.labelMilsec.setText(strMilsec);
            this.labelMin.layout();
            this.labelSec.layout();
            this.labelMilsec.layout();
        }
    }
}
