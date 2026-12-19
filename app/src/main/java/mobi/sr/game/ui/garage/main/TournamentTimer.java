package mobi.sr.game.ui.garage.main;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;

/* JADX INFO: loaded from: classes3.dex */
public class TournamentTimer extends BackgroundTable {
    private static final int VISIBLE_IN_PROC = 1;
    private static final int VISIBLE_NONE = 0;
    private static final int VISIBLE_REMAINING = 1;
    private AdaptiveLabel labelHours;
    private AdaptiveLabel labelInProc;
    private AdaptiveLabel labelMinutes;
    private AdaptiveLabel labelRemaining;
    private AdaptiveLabel labelSeconds;
    private AdaptiveLabel labelSp1;
    private AdaptiveLabel labelSp2;
    private Table table;
    private long time;
    private int visible;
    private int min = 0;
    private int hours = 0;

    private TournamentTimer() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        setPatch(atlasGarage.createPatch("image_button_tournament_timer_bg"));
        setTouchable(Touchable.disabled);
        AdaptiveLabel.AdaptiveLabelStyle styleText = new AdaptiveLabel.AdaptiveLabelStyle();
        styleText.font = fontNeuropol;
        styleText.fontColor = new Color(-269938177);
        styleText.fontSize = 14.5f;
        this.labelInProc = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_MAIN_MENU_TOURNAMENT_TIMER_IN_PROC", new Object[0]), styleText);
        this.labelInProc.setAlignment(1);
        this.labelRemaining = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_MAIN_MENU_TOURNAMENT_TIMER_REMAINING", new Object[0]), styleText);
        this.labelRemaining.setAlignment(1);
        this.table = new Table();
        this.labelHours = AdaptiveLabel.newInstance(styleText);
        this.labelHours.setAlignment(1);
        this.labelSp1 = AdaptiveLabel.newInstance(":", styleText);
        this.labelSp1.setAlignment(1);
        this.labelMinutes = AdaptiveLabel.newInstance(styleText);
        this.labelMinutes.setAlignment(1);
        this.labelSp2 = AdaptiveLabel.newInstance(":", styleText);
        this.labelSp2.setAlignment(1);
        this.labelSeconds = AdaptiveLabel.newInstance(styleText);
        this.labelSeconds.setAlignment(1);
        this.visible = 0;
        setInProc();
    }

    public static TournamentTimer newInstance() {
        TournamentTimer instance = new TournamentTimer();
        return instance;
    }

    public void setRemaining(long time) {
        if (this.visible != 1 || this.time != time) {
            this.visible = 1;
            this.time = time;
            int tsec = (int) (time / 1000);
            int sec = tsec % 60;
            int tmin = tsec / 60;
            int min = tmin % 60;
            int hours = tmin / 60;
            if (hours <= 0 || this.hours != hours || this.min != min) {
                this.hours = hours;
                this.min = min;
                Table root = getRoot();
                root.clear();
                root.add(this.labelRemaining).padBottom(4.0f).row();
                this.table.clear();
                this.labelHours.setValue(hours);
                this.labelMinutes.setFormatText("%02d", Integer.valueOf(min));
                this.labelSeconds.setFormatText("%02d", Integer.valueOf(sec));
                if (hours > 0) {
                    this.table.add(this.labelHours).minWidth(40.0f);
                    this.table.add(this.labelSp1);
                }
                this.table.add(this.labelMinutes).minWidth(40.0f);
                if (hours <= 0) {
                    this.table.add(this.labelSp2);
                    this.table.add(this.labelSeconds).minWidth(40.0f);
                }
                root.add(this.table);
            }
        }
    }

    public void setInProc() {
        if (this.visible != 1) {
            this.visible = 1;
            Table root = getRoot();
            root.clear();
            root.add(this.labelInProc);
        }
    }
}
